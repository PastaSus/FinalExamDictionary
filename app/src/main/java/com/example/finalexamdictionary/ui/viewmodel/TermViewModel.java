package com.example.finalexamdictionary.ui.viewmodel;

import android.app.Application;
import android.util.Pair;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.Transformations;
import androidx.paging.PagingData;

import com.example.finalexamdictionary.data.entity.TermEntity;
import com.example.finalexamdictionary.data.repository.TermRepository;

import java.util.List;

/**
 * ViewModel for the Dictionary screen.
 * Survives configuration changes and provides data to the UI.
 * Uses Paging3 for efficient loading of large datasets.
 */
public class TermViewModel extends AndroidViewModel {

    private final TermRepository repository;

    // LiveData for all terms (non-paged)
    private final LiveData<List<TermEntity>> allTerms;

    // LiveData for categories
    private final LiveData<List<String>> categories;

    // Current search query
    private final MutableLiveData<String> currentQuery = new MutableLiveData<>("");

    // Current category filter
    private final MutableLiveData<String> currentCategory = new MutableLiveData<>(null);

    // Combined query and category for switchMap
    private final LiveData<Pair<String, String>> combinedQuery;

    // Paged search results based on query + category
    private final LiveData<PagingData<TermEntity>> searchResults;

    public TermViewModel(@NonNull Application application) {
        super(application);
        repository = new TermRepository(application);
        allTerms = repository.getAllTerms();
        categories = repository.getAllCategoriesLive();

        // Combine query and category into a Pair LiveData
        combinedQuery = new CombinedLiveData(currentQuery, currentCategory);

        // Use switchMap to automatically switch data sources when query/category changes
        searchResults = Transformations.switchMap(combinedQuery, pair -> {
            String query = pair.first;
            String category = pair.second;

            boolean hasQuery = query != null && !query.trim().isEmpty();
            boolean hasCategory = category != null && !category.isEmpty();

            if (hasQuery && hasCategory) {
                // Both query and category filter active
                return repository.searchByCategoryPaged(query.trim(), category);
            } else if (hasQuery) {
                // Only query filter active
                return repository.searchTermsPaged(query.trim());
            } else if (hasCategory) {
                // Only category filter active
                return repository.getTermsByCategoryPaged(category);
            } else {
                // No filters - show all
                return repository.getAllTermsPaged();
            }
        });
    }

    /**
     * Get paged search results.
     * @return LiveData containing PagingData
     */
    public LiveData<PagingData<TermEntity>> getSearchResults() {
        return searchResults;
    }

    /**
     * Get all terms (non-paged).
     * @return LiveData containing all terms
     */
    public LiveData<List<TermEntity>> getAllTerms() {
        return allTerms;
    }

    /**
     * Get all categories.
     * @return LiveData containing category list
     */
    public LiveData<List<String>> getCategories() {
        return categories;
    }

    /**
     * Update search query.
     * @param query The search query
     */
    public void search(String query) {
        currentQuery.setValue(query);
    }

    /**
     * Get current search query.
     * @return Current query
     */
    public String getCurrentQuery() {
        return currentQuery.getValue();
    }

    /**
     * Set category filter.
     * @param category The category to filter by, or null to clear
     */
    public void setCategoryFilter(String category) {
        currentCategory.setValue(category);
    }

    /**
     * Get current category filter.
     * @return Current category or null
     */
    public String getCurrentCategory() {
        return currentCategory.getValue();
    }

    /**
     * Clear search and show all terms.
     */
    public void clearSearch() {
        currentQuery.setValue("");
        currentCategory.setValue(null);
    }

    /**
     * Insert a new term.
     * @param term The term to insert
     */
    public void insert(TermEntity term) {
        repository.insert(term);
    }

    /**
     * Find a term by exact match.
     * @param term The term to find
     * @return The matching term
     */
    public TermEntity findByTerm(String term) {
        return repository.findByTerm(term);
    }

    /**
     * Get total term count.
     * @return The count
     */
    public int getTermCount() {
        return repository.getTermCount();
    }

    /**
     * Get search result count.
     * @param query The search query
     * @return The count
     */
    public int getSearchResultCount(String query) {
        return repository.getSearchResultCount(query);
    }

    /**
     * Custom LiveData that combines two LiveData sources into a Pair.
     */
    private static class CombinedLiveData extends LiveData<Pair<String, String>> {
        private final MutableLiveData<String> queryLiveData;
        private final MutableLiveData<String> categoryLiveData;
        private final Observer<String> queryObserver = q -> updateValue();
        private final Observer<String> categoryObserver = c -> updateValue();

        CombinedLiveData(MutableLiveData<String> query, MutableLiveData<String> category) {
            this.queryLiveData = query;
            this.categoryLiveData = category;
            updateValue(); // Set initial value
        }

        @Override
        protected void onActive() {
            super.onActive();
            queryLiveData.observeForever(queryObserver);
            categoryLiveData.observeForever(categoryObserver);
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            queryLiveData.removeObserver(queryObserver);
            categoryLiveData.removeObserver(categoryObserver);
        }

        private void updateValue() {
            setValue(new Pair<>(queryLiveData.getValue(), categoryLiveData.getValue()));
        }
    }
}
