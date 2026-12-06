package com.archerx.ide.core.files;

import android.content.Context;
import android.content.Intent;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import mod.hey.studios.code.SrcCodeEditor;

/** Locations and editor hand-off shared by the project explorer and project search. */
public final class ProjectPaths {

    private static final List<String> TEXT_EXTENSIONS = Arrays.asList(
            "txt", "xml", "java", "json", "csv", "html", "css", "js", "md", "log", "sql",
            "yml", "yaml", "properties", "ini", "kt", "kts", "toml", "php", "py", "ts", "sh",
            "c", "h", "cpp", "hpp", "cmake", "pro", "gradle", "aidl");

    private ProjectPaths() {
    }

    private static File sketchwareDir() {
        return new File(android.os.Environment.getExternalStorageDirectory(), ".sketchware");
    }

    /** User-editable project files: java, resource, assets, native, libraries. */
    public static File filesRoot(String scId) {
        return new File(sketchwareDir(), "data/" + scId + "/files");
    }

    /** Output of the last build; read-only in practice, regenerated on every build. */
    public static File generatedRoot(String scId) {
        return new File(sketchwareDir(), "mysc/" + scId + "/app/src/main");
    }

    public static boolean isTextFile(File file) {
        String name = file.getName();
        return name.equalsIgnoreCase("CMakeLists.txt")
                || TEXT_EXTENSIONS.contains(ProjectSearchEngine.extensionOf(name));
    }

    /** Opens the existing source editor; {@code line} is zero-based or -1 for the top. */
    public static void openInEditor(Context context, String scId, File file, int line, int column) {
        Intent intent = new Intent(context, SrcCodeEditor.class);
        intent.putExtra("title", file.getName());
        intent.putExtra("content", file.getAbsolutePath());
        intent.putExtra("sc_id", scId);
        String ext = ProjectSearchEngine.extensionOf(file.getName());
        // These flags only enable "Pretty print" in the editor, same as the existing callers.
        if (ext.equals("java")) intent.putExtra("java", "");
        if (ext.equals("xml")) intent.putExtra("xml", "");
        if (line >= 0) {
            intent.putExtra("goto_line", line);
            intent.putExtra("goto_column", column);
        }
        context.startActivity(intent);
    }
}
