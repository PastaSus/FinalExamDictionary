package com.example.finalexamdictionary;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.LoadState;
import androidx.paging.PagingData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalexamdictionary.data.entity.TermEntity;
import com.example.finalexamdictionary.ui.adapter.TermAdapter;
import com.example.finalexamdictionary.ui.viewmodel.TermViewModel;
import com.example.finalexamdictionary.util.ThemePreferenceManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/**
 * Main Activity for the IT Dictionary application.
 * Features: Search, category filtering, Paging3 lazy loading, detail bottom sheet.
 */
public class MainActivity extends AppCompatActivity {

    private TermViewModel termViewModel;
    private TermAdapter termAdapter;

    // UI Components
    private SearchView searchView;
    private RecyclerView recyclerView;
    private TextView textResultsCount;
    private LinearLayout emptyState;
    private LinearLayout initialState;
    private ProgressBar progressBar;
    private ChipGroup chipGroupCategories;
    private CardView searchCard;
    private androidx.appcompat.widget.Toolbar toolbar;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private ThemePreferenceManager themeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();
        setupSearchView();
        setupCategoryChips();
        
        // Initialize theme manager
        themeManager = new ThemePreferenceManager(this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        updateThemeIcon(menu.findItem(R.id.action_toggle_theme));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_toggle_theme) {
            toggleTheme(item);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Toggle between light and dark theme.
     */
    private void toggleTheme(MenuItem item) {
        boolean isDarkMode = themeManager.toggleTheme();
        updateThemeIcon(item);
        String message = isDarkMode ? getString(R.string.dark_mode) : getString(R.string.light_mode);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Update the theme toggle icon based on current theme.
     */
    private void updateThemeIcon(MenuItem item) {
        if (item != null) {
            boolean isDarkMode = themeManager.isDarkModeEnabled();
            item.setIcon(isDarkMode ? R.drawable.ic_sun : R.drawable.ic_moon);
            item.setTitle(isDarkMode ? R.string.light_mode : R.string.dark_mode);
        }
    }

    /**
     * Initialize all view references.
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        searchView = findViewById(R.id.search_view);
        recyclerView = findViewById(R.id.recycler_terms);
        textResultsCount = findViewById(R.id.text_results_count);
        emptyState = findViewById(R.id.empty_state);
        initialState = findViewById(R.id.initial_state);
        progressBar = findViewById(R.id.progress_bar);
        chipGroupCategories = findViewById(R.id.chip_group_categories);
        searchCard = findViewById(R.id.search_card);
    }

    /**
     * Setup the Toolbar with menu and title.
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setTitle(R.string.app_name);
        }
    }

    /**
     * Setup RecyclerView with adapter and layout manager.
     */
    private void setupRecyclerView() {
        termAdapter = new TermAdapter();
        termAdapter.setOnItemClickListener(this::showTermDetail);
        
        // Add load state listener for loading/error states
        termAdapter.addLoadStateListener(loadStates -> {
            if (loadStates.getRefresh() instanceof LoadState.Loading) {
                showLoading();
            } else if (loadStates.getRefresh() instanceof LoadState.NotLoading) {
                hideLoading();
                if (termAdapter.getItemCount() == 0) {
                    showEmptyState();
                } else {
                    showResults();
                }
            } else if (loadStates.getRefresh() instanceof LoadState.Error) {
                hideLoading();
                showEmptyState();
            }
            return null;
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(termAdapter);
        recyclerView.setHasFixedSize(true);
    }

    /**
     * Initialize ViewModel and observe LiveData.
     */
    private void setupViewModel() {
        termViewModel = new ViewModelProvider(this).get(TermViewModel.class);

        // Observe paged search results
        termViewModel.getSearchResults().observe(this, this::submitData);
    }

    /**
     * Submit data to adapter.
     */
    private void submitData(PagingData<TermEntity> pagingData) {
        termAdapter.submitData(getLifecycle(), pagingData);
    }

    /**
     * Setup SearchView with debounced query listener.
     */
    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Cancel previous search
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }

                if (newText == null || newText.trim().isEmpty()) {
                    showInitialState();
                    termViewModel.search("");
                } else {
                    // Debounce search by 300ms
                    searchRunnable = () -> performSearch(newText);
                    searchHandler.postDelayed(searchRunnable, 300);
                }
                return true;
            }
        });
    }

    /**
     * Setup category filter chips.
     */
    private void setupCategoryChips() {
        // Add "All" chip first
        addCategoryChip(getString(R.string.all_categories), true);
        
        // Observe categories from ViewModel
        termViewModel.getCategories().observe(this, categories -> {
            if (categories != null) {
                // Temporarily remove listener to prevent unwanted triggers
                chipGroupCategories.setOnCheckedStateChangeListener(null);
                
                chipGroupCategories.removeAllViews();
                addCategoryChip(getString(R.string.all_categories), true);
                
                for (String category : categories) {
                    addCategoryChip(category, false);
                }
                
                // Restore selection state after reloading chips
                restoreCategorySelection();
                
                // Reattach listener
                setupChipListener();
            }
        });

        // Set up the chip listener
        setupChipListener();
    }
    
    /**
     * Set up the chip checked change listener.
     */
    private void setupChipListener() {
        chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                // No chip selected - clear filter and show all
                termViewModel.setCategoryFilter(null);
                return;
            }
            
            // Find the ACTUALLY checked chip by iterating children
            Chip selectedChip = null;
            int checkedId = checkedIds.get(0);
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getId() == checkedId) {
                    selectedChip = (Chip) child;
                    break;
                }
            }
            
            if (selectedChip != null) {
                String category = selectedChip.getText().toString();
                if (category.equals(getString(R.string.all_categories))) {
                    termViewModel.setCategoryFilter(null);
                } else {
                    termViewModel.setCategoryFilter(category);
                }
            }
        });
    }
    
    /**
     * Restore the selected category chip based on ViewModel state.
     */
    private void restoreCategorySelection() {
        String currentCategory = termViewModel.getCurrentCategory();
        if (currentCategory == null) {
            // Select "All" chip
            Chip allChip = (Chip) chipGroupCategories.getChildAt(0);
            if (allChip != null) {
                allChip.setChecked(true);
            }
        } else {
            // Find and select the matching category chip
            for (int i = 0; i < chipGroupCategories.getChildCount(); i++) {
                Chip chip = (Chip) chipGroupCategories.getChildAt(i);
                if (chip.getText().toString().equals(currentCategory)) {
                    chip.setChecked(true);
                    break;
                }
            }
        }
    }

    /**
     * Add a category chip to the ChipGroup.
     */
    private void addCategoryChip(String category, boolean isChecked) {
        Chip chip = (Chip) LayoutInflater.from(this)
                .inflate(R.layout.item_category_chip, chipGroupCategories, false);
        chip.setText(category);
        chip.setChecked(isChecked);
        chip.setId(View.generateViewId()); // Generate unique ID for each chip
        chipGroupCategories.addView(chip);
    }

    /**
     * Perform search through ViewModel.
     * @param query The search query
     */
    private void performSearch(String query) {
        if (query != null && !query.trim().isEmpty()) {
            termViewModel.search(query.trim());
        }
    }

    /**
     * Show detail bottom sheet for a term.
     * @param term The term to display
     */
    private void showTermDetail(TermEntity term) {
        BottomSheetDialog bottomSheet = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_term_detail, null);
        
        TextView termTitle = view.findViewById(R.id.detail_term);
        TextView categoryText = view.findViewById(R.id.detail_category);
        TextView definitionText = view.findViewById(R.id.detail_definition);
        MaterialButton shareBtn = view.findViewById(R.id.btn_share);
        MaterialButton copyBtn = view.findViewById(R.id.btn_copy_full);
        
        termTitle.setText(term.getTerm());
        categoryText.setText(term.getCategory());
        definitionText.setText(term.getDefinition());
        
        shareBtn.setOnClickListener(v -> {
            shareTerm(term);
            bottomSheet.dismiss();
        });
        
        copyBtn.setOnClickListener(v -> {
            copyToClipboard(term.getTerm() + ": " + term.getDefinition());
            Toast.makeText(this, R.string.definition_copied, Toast.LENGTH_SHORT).show();
            bottomSheet.dismiss();
        });
        
        bottomSheet.setContentView(view);
        bottomSheet.show();
    }

    /**
     * Share term via system share dialog.
     * @param term The term to share
     */
    private void shareTerm(TermEntity term) {
        String shareText = term.getTerm() + " (" + term.getCategory() + ")\n\n" + term.getDefinition();
        
        android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareText);
        startActivity(android.content.Intent.createChooser(shareIntent, getString(R.string.share)));
    }

    /**
     * Copy text to clipboard.
     * @param text The text to copy
     */
    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("IT Definition", text);
        clipboard.setPrimaryClip(clip);
    }

    /**
     * Display search results in RecyclerView.
     */
    private void showResults() {
        recyclerView.setVisibility(View.VISIBLE);
        textResultsCount.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        initialState.setVisibility(View.GONE);
    }

    /**
     * Show empty state when no results found.
     */
    private void showEmptyState() {
        recyclerView.setVisibility(View.GONE);
        textResultsCount.setVisibility(View.GONE);
        emptyState.setVisibility(View.VISIBLE);
        initialState.setVisibility(View.GONE);
    }

    /**
     * Show initial state before any search.
     */
    private void showInitialState() {
        recyclerView.setVisibility(View.GONE);
        textResultsCount.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        initialState.setVisibility(View.VISIBLE);
    }

    /**
     * Show loading indicator.
     */
    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        initialState.setVisibility(View.GONE);
    }

    /**
     * Hide loading indicator.
     */
    private void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
    }
}
