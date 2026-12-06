package com.archerx.ide.core.files;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * File operations for the project explorer. Every method validates against the sandbox root so a
 * crafted name like "../../x" cannot leave the project tree.
 */
public final class ProjectFileOps {

    private ProjectFileOps() {
    }

    public static List<File> list(File dir) {
        File[] children = dir.listFiles();
        if (children == null) return new ArrayList<>();
        Arrays.sort(children, Comparator
                .comparing((File f) -> !f.isDirectory())
                .thenComparing(f -> f.getName().toLowerCase(Locale.ROOT)));
        return new ArrayList<>(Arrays.asList(children));
    }

    /** @return null if the name is acceptable, otherwise a human-readable reason. */
    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) return "Name can't be empty";
        if (name.equals(".") || name.equals("..")) return "Invalid name";
        if (name.indexOf('/') >= 0 || name.indexOf('\\') >= 0 || name.indexOf('\0') >= 0) {
            return "Name can't contain slashes";
        }
        return null;
    }

    public static boolean isInside(File root, File candidate) {
        try {
            String r = root.getCanonicalPath();
            String c = candidate.getCanonicalPath();
            return c.equals(r) || c.startsWith(r + File.separator);
        } catch (IOException e) {
            return false;
        }
    }

    public static File createFile(File root, File parent, String name) throws IOException {
        File target = prepareTarget(root, parent, name);
        if (!target.createNewFile()) throw new IOException("Could not create " + name);
        return target;
    }

    public static File createFolder(File root, File parent, String name) throws IOException {
        File target = prepareTarget(root, parent, name);
        if (!target.mkdir()) throw new IOException("Could not create " + name);
        return target;
    }

    public static File rename(File root, File file, String newName) throws IOException {
        requireInside(root, file);
        File target = prepareTarget(root, file.getParentFile(), newName);
        if (!file.renameTo(target)) throw new IOException("Could not rename " + file.getName());
        return target;
    }

    public static void delete(File root, File file) throws IOException {
        requireInside(root, file);
        if (isSameLocation(root, file)) throw new IOException("Can't delete the project root");
        deleteRecursive(file);
    }

    /** Copies {@code source} into {@code destDir}, picking a free name on conflict. */
    public static File copy(File root, File source, File destDir) throws IOException {
        requireInside(root, source);
        requireInside(root, destDir);
        if (source.isDirectory() && isInside(source, destDir)) {
            throw new IOException("Can't copy a folder into itself");
        }
        File target = freeName(destDir, source.getName());
        copyRecursive(source, target);
        return target;
    }

    public static File move(File root, File source, File destDir) throws IOException {
        requireInside(root, source);
        requireInside(root, destDir);
        if (isSameLocation(root, source)) throw new IOException("Can't move the project root");
        if (source.isDirectory() && isInside(source, destDir)) {
            throw new IOException("Can't move a folder into itself");
        }
        File target = freeName(destDir, source.getName());
        try {
            Files.move(source.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicFailed) {
            // Cross-volume move: copy, then delete the source only if the copy succeeded.
            copyRecursive(source, target);
            deleteRecursive(source);
        }
        return target;
    }

    private static File prepareTarget(File root, File parent, String name) throws IOException {
        String problem = validateName(name);
        if (problem != null) throw new IOException(problem);
        requireInside(root, parent);
        File target = new File(parent, name.trim());
        if (target.exists()) throw new IOException("\"" + name.trim() + "\" already exists");
        return target;
    }

    private static void requireInside(File root, File file) throws IOException {
        if (!isInside(root, file)) throw new IOException("Path is outside the project");
    }

    private static boolean isSameLocation(File a, File b) {
        try {
            return a.getCanonicalFile().equals(b.getCanonicalFile());
        } catch (IOException e) {
            return false;
        }
    }

    static File freeName(File dir, String name) {
        File candidate = new File(dir, name);
        if (!candidate.exists()) return candidate;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 1; ; i++) {
            candidate = new File(dir, base + " (" + i + ")" + ext);
            if (!candidate.exists()) return candidate;
        }
    }

    private static void copyRecursive(File from, File to) throws IOException {
        if (from.isDirectory()) {
            if (!to.mkdirs() && !to.isDirectory()) throw new IOException("Could not create " + to.getName());
            File[] children = from.listFiles();
            if (children != null) {
                for (File child : children) copyRecursive(child, new File(to, child.getName()));
            }
        } else {
            Files.copy(from.toPath(), to.toPath());
        }
    }

    private static void deleteRecursive(File file) throws IOException {
        // Don't follow symlinks into other trees; just unlink them.
        if (file.isDirectory() && !Files.isSymbolicLink(file.toPath())) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) deleteRecursive(child);
            }
        }
        if (!file.delete() && file.exists()) throw new IOException("Could not delete " + file.getName());
    }
}
