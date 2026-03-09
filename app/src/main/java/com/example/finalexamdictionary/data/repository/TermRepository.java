package com.example.finalexamdictionary.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.paging.Pager;
import androidx.paging.PagingConfig;
import androidx.paging.PagingData;
import androidx.paging.PagingLiveData;

import com.example.finalexamdictionary.data.dao.TermDao;
import com.example.finalexamdictionary.data.database.AppDatabase;
import com.example.finalexamdictionary.data.entity.TermEntity;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * Repository class that abstracts access to the data sources.
 * Provides Paging3 support for efficient loading of large datasets.
 */
public class TermRepository {

    // Page size for Paging3 - loads 30 items at a time
    private static final int PAGE_SIZE = 30;
    // Prefetch distance - start loading next page when 10 items from end
    private static final int PREFETCH_DISTANCE = 10;
    // Max items in memory
    private static final int MAX_SIZE = 200;

    private final TermDao termDao;
    private final LiveData<List<TermEntity>> allTerms;

    public TermRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        termDao = db.termDao();
        allTerms = termDao.getAllTerms();
    }

    /**
     * Get Pager for all terms with Paging3.
     * Provides lazy loading for the RecyclerView.
     * @return Pager for all terms
     */
    public Pager<Integer, TermEntity> getAllTermsPager() {
        return new Pager<>(
            new PagingConfig(
                PAGE_SIZE,
                PREFETCH_DISTANCE,
                false, // enablePlaceholders
                MAX_SIZE,
                PagingConfig.MAX_SIZE_UNBOUNDED,
                PagingConfig.MAX_SIZE_UNBOUNDED
            ),
            () -> termDao.getAllTermsPaged()
        );
    }

    /**
     * Get LiveData<PagingData> for all terms.
     * @return LiveData containing PagingData
     */
    public LiveData<PagingData<TermEntity>> getAllTermsPaged() {
        return PagingLiveData.getLiveData(getAllTermsPager());
    }

    /**
     * Get Pager for search results.
     * @param query The search query
     * @return Pager for search results
     */
    public Pager<Integer, TermEntity> getSearchPager(String query) {
        String searchQuery = "%" + query + "%";
        return new Pager<>(
            new PagingConfig(
                PAGE_SIZE,
                PREFETCH_DISTANCE,
                false,
                MAX_SIZE
            ),
            () -> termDao.searchTermsPaged(searchQuery)
        );
    }

    /**
     * Get LiveData<PagingData> for search results.
     * @param query The search query
     * @return LiveData containing PagingData
     */
    public LiveData<PagingData<TermEntity>> searchTermsPaged(String query) {
        return PagingLiveData.getLiveData(getSearchPager(query));
    }

    /**
     * Get Pager for category-filtered results.
     * @param category The category to filter by
     * @return Pager for category results
     */
    public Pager<Integer, TermEntity> getCategoryPager(String category) {
        return new Pager<>(
            new PagingConfig(
                PAGE_SIZE,
                PREFETCH_DISTANCE,
                false,
                MAX_SIZE
            ),
            () -> termDao.getTermsByCategoryPaged(category)
        );
    }

    /**
     * Get LiveData<PagingData> for category results.
     * @param category The category name
     * @return LiveData containing PagingData
     */
    public LiveData<PagingData<TermEntity>> getTermsByCategoryPaged(String category) {
        return PagingLiveData.getLiveData(getCategoryPager(category));
    }

    /**
     * Get Pager for search results filtered by category.
     * @param query The search query
     * @param category The category to filter by
     * @return Pager for filtered search results
     */
    public Pager<Integer, TermEntity> getSearchByCategoryPager(String query, String category) {
        String searchQuery = "%" + query + "%";
        return new Pager<>(
            new PagingConfig(
                PAGE_SIZE,
                PREFETCH_DISTANCE,
                false,
                MAX_SIZE
            ),
            () -> termDao.searchByCategoryPaged(searchQuery, category)
        );
    }

    /**
     * Get LiveData<PagingData> for search results filtered by category.
     * @param query The search query
     * @param category The category name
     * @return LiveData containing PagingData
     */
    public LiveData<PagingData<TermEntity>> searchByCategoryPaged(String query, String category) {
        return PagingLiveData.getLiveData(getSearchByCategoryPager(query, category));
    }

    /**
     * Get all terms as LiveData (non-paged).
     * @return LiveData containing all terms
     */
    public LiveData<List<TermEntity>> getAllTerms() {
        return allTerms;
    }

    /**
     * Get all categories.
     * @return List of category names
     */
    public List<String> getAllCategories() {
        Future<List<String>> future = AppDatabase.databaseWriteExecutor.submit(
            (Callable<List<String>>) termDao::getAllCategories
        );

        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get all categories as LiveData.
     * @return LiveData containing category names
     */
    public LiveData<List<String>> getAllCategoriesLive() {
        return termDao.getAllCategoriesLive();
    }

    /**
     * Search for terms by partial match (non-paged).
     * @param query The search query
     * @return List of matching terms
     */
    public List<TermEntity> searchTerms(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }

        Future<List<TermEntity>> future = AppDatabase.databaseWriteExecutor.submit(
            () -> termDao.searchPartial(query.trim())
        );

        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Find a term by exact match.
     * @param term The term to find
     * @return The matching term or null
     */
    public TermEntity findByTerm(String term) {
        if (term == null || term.trim().isEmpty()) {
            return null;
        }

        Future<TermEntity> future = AppDatabase.databaseWriteExecutor.submit(
            () -> termDao.findByTerm(term.trim())
        );

        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get search result count.
     * @param query The search query
     * @return Count of results
     */
    public int getSearchResultCount(String query) {
        if (query == null || query.trim().isEmpty()) {
            return 0;
        }

        Future<Integer> future = AppDatabase.databaseWriteExecutor.submit(
            () -> termDao.getSearchResultCount(query.trim())
        );

        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Insert a new term.
     * @param term The term to insert
     */
    public void insert(TermEntity term) {
        AppDatabase.databaseWriteExecutor.execute(() -> termDao.insert(term));
    }

    /**
     * Delete all terms.
     */
    public void deleteAll() {
        AppDatabase.databaseWriteExecutor.execute(termDao::deleteAll);
    }

    /**
     * Get the count of all terms.
     * @return The number of terms
     */
    public int getTermCount() {
        Future<Integer> future = AppDatabase.databaseWriteExecutor.submit(
            (Callable<Integer>) termDao::getCount
        );

        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
