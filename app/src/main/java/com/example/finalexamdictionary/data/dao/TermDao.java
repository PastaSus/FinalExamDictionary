package com.example.finalexamdictionary.data.dao;

import androidx.lifecycle.LiveData;
import androidx.paging.DataSource;
import androidx.paging.PagingSource;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.finalexamdictionary.data.entity.TermEntity;

import java.util.List;

/**
 * Data Access Object for dictionary terms.
 * Provides case-insensitive search methods and Paging3 support for efficient loading.
 */
@Dao
public interface TermDao {

    /**
     * Find a term by ID.
     * @param id The term ID
     * @return The matching term or null if not found
     */
    @Query("SELECT * FROM dictionary WHERE id = :id LIMIT 1")
    TermEntity findById(int id);

    /**
     * Find a term by exact match (case-insensitive due to COLLATE NOCASE).
     * @param term The term to search for
     * @return The matching term or null if not found
     */
    @Query("SELECT * FROM dictionary WHERE term = :term COLLATE NOCASE LIMIT 1")
    TermEntity findByTerm(String term);

    /**
     * Find a term by exact match with LiveData for reactive updates.
     * @param term The term to search for
     * @return LiveData containing the matching term
     */
    @Query("SELECT * FROM dictionary WHERE term = :term COLLATE NOCASE LIMIT 1")
    LiveData<TermEntity> findByTermLive(String term);

    /**
     * Search for terms containing the query string (partial match).
     * Case-insensitive search using LIKE and COLLATE NOCASE.
     * @param query The search query
     * @return List of matching terms
     */
    @Query("SELECT * FROM dictionary WHERE term LIKE '%' || :query || '%' COLLATE NOCASE ORDER BY term ASC")
    List<TermEntity> searchPartial(String query);

    /**
     * Search for terms containing the query string with LiveData.
     * @param query The search query
     * @return LiveData containing list of matching terms
     */
    @Query("SELECT * FROM dictionary WHERE term LIKE '%' || :query || '%' COLLATE NOCASE ORDER BY term ASC")
    LiveData<List<TermEntity>> searchPartialLive(String query);

    /**
     * Get all terms ordered alphabetically.
     * @return LiveData containing all terms
     */
    @Query("SELECT * FROM dictionary ORDER BY term ASC")
    LiveData<List<TermEntity>> getAllTerms();

    /**
     * Get all terms as a list (non-reactive).
     * @return List of all terms
     */
    @Query("SELECT * FROM dictionary ORDER BY term ASC")
    List<TermEntity> getAllTermsList();

    /**
     * Get PagingSource for all terms - used by Paging3.
     * @return PagingSource for pagination
     */
    @Query("SELECT * FROM dictionary ORDER BY term ASC")
    PagingSource<Integer, TermEntity> getAllTermsPaged();

    /**
     * Search with Paging3 support for pagination.
     * @param query The search query with wildcards
     * @return PagingSource for paginated search results
     */
    @Query("SELECT * FROM dictionary WHERE term LIKE :query COLLATE NOCASE ORDER BY term ASC")
    PagingSource<Integer, TermEntity> searchTermsPaged(String query);

    /**
     * Get terms by category with Paging3 support.
     * @param category The category to filter by
     * @return PagingSource for paginated category results
     */
    @Query("SELECT * FROM dictionary WHERE category = :category ORDER BY term ASC")
    PagingSource<Integer, TermEntity> getTermsByCategoryPaged(String category);

    /**
     * Get all unique categories.
     * @return List of category names
     */
    @Query("SELECT DISTINCT category FROM dictionary ORDER BY category ASC")
    List<String> getAllCategories();

    /**
     * Get all unique categories as LiveData.
     * @return LiveData containing list of category names
     */
    @Query("SELECT DISTINCT category FROM dictionary ORDER BY category ASC")
    LiveData<List<String>> getAllCategoriesLive();

    /**
     * Search with category filter.
     * @param query The search query
     * @param category The category to filter by
     * @return List of matching terms
     */
    @Query("SELECT * FROM dictionary WHERE term LIKE '%' || :query || '%' AND category = :category COLLATE NOCASE ORDER BY term ASC")
    List<TermEntity> searchByCategory(String query, String category);

    /**
     * Search with category filter using Paging3.
     * @param query The search query with wildcards
     * @param category The category to filter by
     * @return PagingSource for paginated results
     */
    @Query("SELECT * FROM dictionary WHERE term LIKE :query AND category = :category ORDER BY term ASC")
    PagingSource<Integer, TermEntity> searchByCategoryPaged(String query, String category);

    /**
     * Get count of terms matching search query.
     * @param query The search query
     * @return Count of matching terms
     */
    @Query("SELECT COUNT(*) FROM dictionary WHERE term LIKE '%' || :query || '%' COLLATE NOCASE")
    int getSearchResultCount(String query);

    /**
     * Get count of terms in a category.
     * @param category The category name
     * @return Count of terms
     */
    @Query("SELECT COUNT(*) FROM dictionary WHERE category = :category")
    int getCategoryCount(String category);

    /**
     * Insert a single term.
     * @param term The term to insert
     * @return The row ID of the inserted term
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(TermEntity term);

    /**
     * Insert multiple terms.
     * @param terms The terms to insert
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(TermEntity... terms);

    /**
     * Delete all terms from the dictionary.
     */
    @Query("DELETE FROM dictionary")
    void deleteAll();

    /**
     * Get the count of all terms.
     * @return The number of terms in the dictionary
     */
    @Query("SELECT COUNT(*) FROM dictionary")
    int getCount();

    /**
     * Legacy DataSource.Factory for backwards compatibility.
     * @return DataSource.Factory for pagination
     */
    @Query("SELECT * FROM dictionary ORDER BY term ASC")
    DataSource.Factory<Integer, TermEntity> getAllTermsDataSource();
}
