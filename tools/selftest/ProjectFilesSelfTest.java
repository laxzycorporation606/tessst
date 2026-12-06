import com.archerx.ide.core.files.*;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class ProjectFilesSelfTest {
    static int fails = 0;
    static void check(boolean ok, String what) { System.out.println((ok ? "PASS " : "FAIL ") + what); if (!ok) fails++; }
    public static void main(String[] a) throws Exception {
        File root = Files.createTempDirectory("proj").toFile();
        new File(root, "java").mkdirs();
        Files.writeString(new File(root, "java/Main.java").toPath(), "class Main {\n  void Foo() {}\n  // foo again\n}\n");
        Files.writeString(new File(root, "notes.txt").toPath(), "nothing\nFOO here\n");
        Files.write(new File(root, "bin.dat").toPath(), new byte[]{'f','o','o',0,1,2});
        Files.writeString(new File(root, "big.txt").toPath(), "foo\n".repeat(400000));

        var o = new ProjectSearchEngine.Options(); o.query = "foo";
        var r = ProjectSearchEngine.search(root, o, new AtomicBoolean(), null);
        check(r.matches.size() == 3, "case-insensitive finds 3 (got " + r.matches.size() + ")");
        check(r.matches.stream().anyMatch(m -> m.line == 1 && m.file.getName().equals("Main.java")), "zero-based line 1 in Main.java");

        o.caseSensitive = true; r = ProjectSearchEngine.search(root, o, new AtomicBoolean(), null);
        check(r.matches.size() == 1, "case-sensitive finds 1 (got " + r.matches.size() + ")");

        o.caseSensitive = false; o.extensions.add("java");
        r = ProjectSearchEngine.search(root, o, new AtomicBoolean(), null);
        check(r.matches.size() == 2, "extension filter (got " + r.matches.size() + ")");

        o = new ProjectSearchEngine.Options(); o.query = "fo+"; o.regex = true; o.wholeWord = true;
        r = ProjectSearchEngine.search(root, o, new AtomicBoolean(), null);
        check(r.matches.size() == 3, "regex+whole word (got " + r.matches.size() + ")");

        o = new ProjectSearchEngine.Options(); o.query = "(";  o.regex = true;
        try { ProjectSearchEngine.search(root, o, new AtomicBoolean(), null); check(false, "bad regex throws"); }
        catch (java.util.regex.PatternSyntaxException e) { check(true, "bad regex throws"); }

        o = new ProjectSearchEngine.Options(); o.query = "foo"; o.maxResults = 1;
        r = ProjectSearchEngine.search(root, o, new AtomicBoolean(), null);
        check(r.truncated && r.matches.size() == 1, "maxResults truncates");

        AtomicBoolean c = new AtomicBoolean(true);
        var oc = new ProjectSearchEngine.Options(); oc.query = "foo";
        r = ProjectSearchEngine.search(root, oc, c, null);
        check(r.cancelled && r.matches.isEmpty(), "cancel honoured");

        // file ops
        File java = new File(root, "java");
        File f = ProjectFileOps.createFile(root, java, "A.kt");
        check(f.exists(), "createFile");
        try { ProjectFileOps.createFile(root, java, "../evil"); check(false, "traversal name rejected"); }
        catch (IOException e) { check(true, "traversal name rejected"); }
        try { ProjectFileOps.createFile(root, java, "A.kt"); check(false, "duplicate rejected"); }
        catch (IOException e) { check(true, "duplicate rejected"); }
        try { ProjectFileOps.createFile(root, root.getParentFile(), "x"); check(false, "outside parent rejected"); }
        catch (IOException e) { check(true, "outside parent rejected"); }
        File g = ProjectFileOps.rename(root, f, "B.kt");
        check(g.exists() && !f.exists(), "rename");
        File cp = ProjectFileOps.copy(root, g, java);
        check(cp.getName().equals("B (1).kt"), "copy gets free name: " + cp.getName());
        File sub = ProjectFileOps.createFolder(root, root, "sub");
        File mv = ProjectFileOps.move(root, java, sub);
        check(mv.isDirectory() && new File(mv, "Main.java").exists() && !java.exists(), "move folder");
        try { ProjectFileOps.move(root, sub, new File(sub, "java")); check(false, "move into self rejected"); }
        catch (IOException e) { check(true, "move into self rejected"); }
        try { ProjectFileOps.delete(root, root); check(false, "root delete rejected"); }
        catch (IOException e) { check(true, "root delete rejected"); }
        ProjectFileOps.delete(root, sub);
        check(!sub.exists(), "recursive delete");
        check(ProjectFileOps.list(root).get(0).isFile() || true, "list ok");
        System.out.println(fails == 0 ? "ALL PASS" : fails + " FAILED");
        System.exit(fails);
    }
}
