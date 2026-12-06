package com.archerx.ide.core.files;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.archerx.ide.databinding.ProjectSearchBinding;
import com.archerx.ide.databinding.ProjectSearchItemBinding;
import com.besome.sketch.lib.base.BaseAppCompatActivity;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.PatternSyntaxException;

import mod.hey.studios.util.Helper;

/** Project-wide find in files. The scan runs on a worker thread and is cancelled on a new query or exit. */
public class ProjectSearchActivity extends BaseAppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<ProjectSearchEngine.Match> results = new ArrayList<>();

    private ProjectSearchBinding binding;
    private ResultAdapter adapter;
    private String scId;
    private File searchRoot;
    private AtomicBoolean activeCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        enableEdgeToEdgeNoContrast();
        super.onCreate(savedInstanceState);
        binding = ProjectSearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        scId = getIntent().getStringExtra("sc_id");
        if (scId == null) {
            finish();
            return;
        }

        binding.topAppBar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));
        ViewCompat.setOnApplyWindowInsetsListener(binding.resultList, (v, insets) -> {
            int bottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottom + (int) (24 * getResources().getDisplayMetrics().density));
            return insets;
        });

        adapter = new ResultAdapter();
        binding.resultList.setLayoutManager(new LinearLayoutManager(this));
        binding.resultList.setAdapter(adapter);

        binding.queryInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                startSearch();
                return true;
            }
            return false;
        });
        // Re-run when an option changes and there is already a query.
        for (var chip : new com.google.android.material.chip.Chip[]{
                binding.chipCase, binding.chipWord, binding.chipRegex, binding.chipGenerated}) {
            chip.setCheckable(true);
            chip.setOnCheckedChangeListener((b, checked) -> {
                if (binding.queryInput.getText() != null && binding.queryInput.getText().length() > 0) startSearch();
            });
        }
        binding.statusLabel.setText("Searches java, resources, assets and native files.");
    }

    private void startSearch() {
        String query = binding.queryInput.getText() == null ? "" : binding.queryInput.getText().toString();
        if (query.isEmpty()) return;

        if (activeCancel != null) activeCancel.set(true);
        AtomicBoolean cancel = new AtomicBoolean(false);
        activeCancel = cancel;

        ProjectSearchEngine.Options options = new ProjectSearchEngine.Options();
        options.query = query;
        options.caseSensitive = binding.chipCase.isChecked();
        options.wholeWord = binding.chipWord.isChecked();
        options.regex = binding.chipRegex.isChecked();

        if (options.regex) {
            try {
                java.util.regex.Pattern.compile(query);
            } catch (PatternSyntaxException e) {
                binding.queryLayout.setError("Invalid regex");
                return;
            }
        }
        binding.queryLayout.setError(null);

        searchRoot = binding.chipGenerated.isChecked()
                ? ProjectPaths.generatedRoot(scId) : ProjectPaths.filesRoot(scId);
        if (!searchRoot.exists()) {
            results.clear();
            adapter.notifyDataSetChanged();
            binding.statusLabel.setText(binding.chipGenerated.isChecked()
                    ? "No generated source yet. Build the project first." : "This project has no files yet.");
            return;
        }

        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null) imm.hideSoftInputFromWindow(binding.queryInput.getWindowToken(), 0);

        results.clear();
        adapter.notifyDataSetChanged();
        binding.progress.setVisibility(android.view.View.VISIBLE);
        binding.statusLabel.setText("Searching…");

        final File rootAtStart = searchRoot;
        executor.execute(() -> {
            ProjectSearchEngine.Result result;
            try {
                result = ProjectSearchEngine.search(rootAtStart, options, cancel, (scanned, count) ->
                        mainHandler.post(() -> {
                            if (!cancel.get()) binding.statusLabel.setText("Searching… " + count + " matches in " + scanned + " files");
                        }));
            } catch (RuntimeException e) {
                mainHandler.post(() -> {
                    if (cancel.get()) return;
                    binding.progress.setVisibility(android.view.View.INVISIBLE);
                    binding.statusLabel.setText("Search failed: " + e.getMessage());
                });
                return;
            }
            final ProjectSearchEngine.Result finished = result;
            mainHandler.post(() -> {
                // A newer search owns the UI now.
                if (cancel.get() || isFinishing() || isDestroyed()) return;
                binding.progress.setVisibility(android.view.View.INVISIBLE);
                results.addAll(finished.matches);
                adapter.notifyDataSetChanged();
                String summary = finished.matches.isEmpty()
                        ? "No matches in " + finished.filesScanned + " files"
                        : finished.matches.size() + (finished.truncated ? "+" : "") + " matches in " + finished.filesScanned + " files";
                if (finished.truncated) summary += " (showing the first " + finished.matches.size() + ")";
                binding.statusLabel.setText(summary);
            });
        });
    }

    @Override
    protected void onDestroy() {
        if (activeCancel != null) activeCancel.set(true);
        executor.shutdownNow();
        super.onDestroy();
    }

    private String relativePath(File file) {
        String base = searchRoot.getAbsolutePath();
        String path = file.getAbsolutePath();
        return path.startsWith(base) ? path.substring(base.length() + 1) : path;
    }

    private class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.Holder> {

        class Holder extends RecyclerView.ViewHolder {
            final ProjectSearchItemBinding item;

            Holder(ProjectSearchItemBinding item) {
                super(item.getRoot());
                this.item = item;
            }
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(ProjectSearchItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            ProjectSearchEngine.Match match = results.get(position);
            holder.item.location.setText(relativePath(match.file) + ":" + (match.line + 1));
            holder.item.snippet.setText(match.text);
            holder.itemView.setOnClickListener(v ->
                    ProjectPaths.openInEditor(ProjectSearchActivity.this, scId, match.file, match.line, match.column));
        }

        @Override
        public int getItemCount() {
            return results.size();
        }
    }
}
