package com.archerx.ide.core.files;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Text search across a project directory. Pure Java so it can run off the main thread
 * and be tested without Android. Binary and oversized files are skipped.
 */
public final class ProjectSearchEngine {

    public static final long MAX_FILE_BYTES = 1024 * 1024;
    public static final int MAX_LINE_CHARS = 300;

    public static final class Options {
        public String query = "";
        public boolean caseSensitive;
        public boolean regex;
        public boolean wholeWord;
        /** Lower-case extensions without the dot; empty means every text file. */
        public List<String> extensions = new ArrayList<>();
        public int maxResults = 500;
    }

    public static final class Match {
        public final File file;
        /** Zero-based, as expected by the editor. */
        public final int line;
        public final int column;
        public final String text;

        Match(File file, int line, int column, String text) {
            this.file = file;
            this.line = line;
            this.column = column;
            this.text = text;
        }
    }

    public static final class Result {
        public final List<Match> matches = new ArrayList<>();
        public int filesScanned;
        public boolean truncated;
        public boolean cancelled;
    }

    public interface Listener {
        /** Called on the search thread. */
        void onProgress(int filesScanned, int matchCount);
    }

    private ProjectSearchEngine() {
    }

    /** @throws PatternSyntaxException if {@link Options#regex} is set and the query is invalid */
    public static Result search(File root, Options options, AtomicBoolean cancel, Listener listener) {
        Result result = new Result();
        if (options.query == null || options.query.isEmpty() || root == null || !root.exists()) {
            return result;
        }
        Pattern pattern = compile(options);
        walk(root, options, pattern, result, cancel, listener);
        return result;
    }

    static Pattern compile(Options options) {
        String source = options.regex ? options.query : Pattern.quote(options.query);
        if (options.wholeWord) {
            source = "\\b(?:" + source + ")\\b";
        }
        int flags = options.caseSensitive ? 0 : (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        return Pattern.compile(source, flags);
    }

    private static boolean walk(File node, Options options, Pattern pattern, Result result,
                                AtomicBoolean cancel, Listener listener) {
        if (cancel != null && cancel.get()) {
            result.cancelled = true;
            return false;
        }
        if (node.isDirectory()) {
            File[] children = node.listFiles();
            if (children == null) return true;
            Arrays.sort(children, Comparator.comparing(f -> f.getName().toLowerCase(Locale.ROOT)));
            for (File child : children) {
                if (child.getName().startsWith(".") && child.isDirectory()) continue;
                // Symlinks could escape the project or loop forever.
                if (Files.isSymbolicLink(child.toPath())) continue;
                if (!walk(child, options, pattern, result, cancel, listener)) return false;
            }
            return true;
        }
        if (!matchesExtension(node, options.extensions) || node.length() > MAX_FILE_BYTES) {
            return true;
        }
        try {
            searchFile(node, pattern, options, result);
        } catch (IOException ignored) {
            // Unreadable file: skip it rather than abort the whole search.
        }
        result.filesScanned++;
        if (listener != null && result.filesScanned % 20 == 0) {
            listener.onProgress(result.filesScanned, result.matches.size());
        }
        if (result.matches.size() >= options.maxResults) {
            result.truncated = true;
            return false;
        }
        return true;
    }

    private static boolean matchesExtension(File file, List<String> extensions) {
        if (extensions == null || extensions.isEmpty()) return true;
        String ext = extensionOf(file.getName());
        return extensions.contains(ext);
    }

    public static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static void searchFile(File file, Pattern pattern, Options options, Result result) throws IOException {
        if (looksBinary(file)) return;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(file.toPath()), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                java.util.regex.Matcher m = pattern.matcher(line);
                if (m.find()) {
                    result.matches.add(new Match(file, lineNumber, m.start(), clip(line, m.start())));
                    if (result.matches.size() >= options.maxResults) {
                        result.truncated = true;
                        return;
                    }
                }
                lineNumber++;
            }
        }
    }

    /** A NUL byte in the first 4 KB is a reliable-enough signal for non-text content. */
    static boolean looksBinary(File file) throws IOException {
        byte[] head = new byte[4096];
        try (InputStream in = Files.newInputStream(file.toPath())) {
            int n = in.read(head);
            for (int i = 0; i < n; i++) {
                if (head[i] == 0) return true;
            }
        }
        return false;
    }

    private static String clip(String line, int matchStart) {
        String trimmed = line.strip();
        if (trimmed.length() <= MAX_LINE_CHARS) return trimmed;
        int offset = Math.max(0, line.indexOf(trimmed) );
        int from = Math.max(0, Math.min(matchStart - offset - 40, trimmed.length() - MAX_LINE_CHARS));
        return (from > 0 ? "…" : "") + trimmed.substring(from, Math.min(trimmed.length(), from + MAX_LINE_CHARS));
    }
}
