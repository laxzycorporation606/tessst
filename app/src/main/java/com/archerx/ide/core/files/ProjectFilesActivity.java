package com.archerx.ide.core.files;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.Formatter;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.PopupMenu;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.archerx.ide.R;
import com.archerx.ide.databinding.ProjectFileItemBinding;
import com.archerx.ide.databinding.ProjectFilesBinding;
import com.archerx.ide.utility.SketchwareUtil;
import com.besome.sketch.lib.base.BaseAppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import mod.hey.studios.util.Helper;

/**
 * Touch-friendly explorer for a project's editable files. Operations are confined to the project's
 * {@code files} directory; see {@link ProjectFileOps}.
 */
public class ProjectFilesActivity extends BaseAppCompatActivity {

    private ProjectFilesBinding binding;
    private String scId;
    private File root;
    private File current;
    private final List<File> items = new ArrayList<>();
    private FileAdapter adapter;

    /** Simple in-memory clipboard; cleared when the Activity is destroyed. */
    private File clipboard;
    private boolean clipboardIsCut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        enableEdgeToEdgeNoContrast();
        super.onCreate(savedInstanceState);
        binding = ProjectFilesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        scId = getIntent().getStringExtra("sc_id");
        if (scId == null) {
            finish();
            return;
        }

        root = ProjectPaths.filesRoot(scId);
        if (!root.exists() && !root.mkdirs()) {
            SketchwareUtil.toastError("Can't access the project folder");
            finish();
            return;
        }
        current = root;

        binding.topAppBar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));
        ViewCompat.setOnApplyWindowInsetsListener(binding.fileList, (v, insets) -> {
            int bottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottom + (int) (24 * getResources().getDisplayMetrics().density));
            return insets;
        });

        adapter = new FileAdapter();
        binding.fileList.setLayoutManager(new LinearLayoutManager(this));
        binding.fileList.setAdapter(adapter);

        buildMenu();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!current.equals(root)) {
                    navigateTo(current.getParentFile());
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        navigateTo(current);
    }

    private void buildMenu() {
        Menu menu = binding.topAppBar.getMenu();
        menu.clear();
        menu.add(Menu.NONE, 1, Menu.NONE, R.string.archerx_files_search)
                .setIcon(R.drawable.ic_mtrl_search)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        menu.add(Menu.NONE, 2, Menu.NONE, R.string.archerx_files_new_file);
        menu.add(Menu.NONE, 3, Menu.NONE, R.string.archerx_files_new_folder);
        menu.add(Menu.NONE, 4, Menu.NONE, R.string.archerx_files_paste);
        binding.topAppBar.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1 -> {
                    Intent intent = new Intent(this, ProjectSearchActivity.class);
                    intent.putExtra("sc_id", scId);
                    startActivity(intent);
                }
                case 2 -> promptName(getString(R.string.archerx_files_new_file), "", name -> {
                    File created = ProjectFileOps.createFile(root, current, name);
                    refresh();
                    open(created);
                });
                case 3 -> promptName(getString(R.string.archerx_files_new_folder), "", name -> {
                    ProjectFileOps.createFolder(root, current, name);
                    refresh();
                });
                case 4 -> paste();
                default -> {
                    return false;
                }
            }
            return true;
        });
        updatePasteVisibility();
    }

    private void updatePasteVisibility() {
        MenuItem paste = binding.topAppBar.getMenu().findItem(4);
        if (paste != null) paste.setVisible(clipboard != null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Files may have been saved from the editor.
        if (adapter != null) refresh();
    }

    private void navigateTo(File dir) {
        current = dir;
        refresh();
    }

    private void refresh() {
        items.clear();
        items.addAll(ProjectFileOps.list(current));
        adapter.notifyDataSetChanged();
        binding.emptyLabel.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        String relative = current.equals(root) ? "" : current.getAbsolutePath().substring(root.getAbsolutePath().length());
        binding.pathLabel.setText("files" + relative);
    }

    private void open(File file) {
        if (file.isDirectory()) {
            navigateTo(file);
        } else if (ProjectPaths.isTextFile(file)) {
            ProjectPaths.openInEditor(this, scId, file, -1, 0);
        } else {
            SketchwareUtil.toast("No built-in viewer for this file type");
        }
    }

    private void showActions(View anchor, File file) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add("Rename");
        popup.getMenu().add("Copy");
        popup.getMenu().add("Move");
        popup.getMenu().add("Delete");
        popup.setOnMenuItemClickListener(item -> {
            switch (item.getTitle().toString()) {
                case "Rename" -> promptName("Rename", file.getName(), name -> {
                    ProjectFileOps.rename(root, file, name);
                    refresh();
                });
                case "Copy" -> setClipboard(file, false);
                case "Move" -> setClipboard(file, true);
                case "Delete" -> confirmDelete(file);
                default -> {
                    return false;
                }
            }
            return true;
        });
        popup.show();
    }

    private void setClipboard(File file, boolean cut) {
        clipboard = file;
        clipboardIsCut = cut;
        updatePasteVisibility();
        SketchwareUtil.toast((cut ? "Ready to move " : "Ready to copy ") + file.getName() + ". Open a folder and tap Paste.");
    }

    private void paste() {
        if (clipboard == null) return;
        File source = clipboard;
        boolean cut = clipboardIsCut;
        runOp(() -> {
            if (cut) ProjectFileOps.move(root, source, current);
            else ProjectFileOps.copy(root, source, current);
            if (cut) {
                clipboard = null;
                updatePasteVisibility();
            }
            refresh();
        });
    }

    private void confirmDelete(File file) {
        String what = file.isDirectory() ? "folder \"" + file.getName() + "\" and everything in it" : "\"" + file.getName() + "\"";
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete")
                .setMessage("Delete " + what + "? This can't be undone.")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Delete", (d, w) -> runOp(() -> {
                    ProjectFileOps.delete(root, file);
                    if (file.equals(clipboard)) {
                        clipboard = null;
                        updatePasteVisibility();
                    }
                    refresh();
                }))
                .show();
    }

    private interface Op {
        void run() throws IOException;
    }

    private interface NameOp {
        void run(String name) throws IOException;
    }

    private void runOp(Op op) {
        try {
            op.run();
        } catch (IOException e) {
            SketchwareUtil.toastError(e.getMessage() != null ? e.getMessage() : "Operation failed");
            refresh();
        }
    }

    private void promptName(String title, String initial, NameOp onConfirm) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(initial);
        input.selectAll();
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        android.widget.FrameLayout container = new android.widget.FrameLayout(this);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setView(container)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (d, w) -> runOp(() -> onConfirm.run(input.getText().toString())))
                .show();
    }

    private class FileAdapter extends RecyclerView.Adapter<FileAdapter.Holder> {
        private final DateFormat dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);

        class Holder extends RecyclerView.ViewHolder {
            final ProjectFileItemBinding item;

            Holder(ProjectFileItemBinding item) {
                super(item.getRoot());
                this.item = item;
            }
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(ProjectFileItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            File file = items.get(position);
            holder.item.icon.setImageResource(file.isDirectory() ? R.drawable.ic_mtrl_folder : R.drawable.ic_mtrl_file);
            holder.item.name.setText(file.getName());
            String modified = dateFormat.format(new Date(file.lastModified()));
            if (file.isDirectory()) {
                String[] children = file.list();
                int count = children == null ? 0 : children.length;
                holder.item.meta.setText(count + (count == 1 ? " item" : " items") + " · " + modified);
            } else {
                holder.item.meta.setText(Formatter.formatShortFileSize(ProjectFilesActivity.this, file.length()) + " · " + modified);
            }
            holder.itemView.setOnClickListener(v -> open(file));
            holder.itemView.setOnLongClickListener(v -> {
                showActions(v, file);
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
