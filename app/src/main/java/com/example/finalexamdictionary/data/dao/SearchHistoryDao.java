package com.example.finalexamdictionary.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.finalexamdictionary.data.entity.SearchHistoryEntity;

import java.util.List;

/**
 * DAO for search history.
 */
@Dao
public interface SearchHistoryDao {

    /**
     * Save a search query to history.
     * @param history The search history entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSearch(SearchHistoryEntity history);

    /**
     * Get recent searches ordered by timestamp.
     * @param limit Maximum number of results
     * @return List of recent searches
     */
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    List<SearchHistoryEntity> getRecentSearches(int limit);

    /**
     * Get recent searches as LiveData.
     * @param limit Maximum number of results
     * @return LiveData of recent searches
     */
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    LiveData<List<SearchHistoryEntity>> getRecentSearchesLive(int limit);

    /**
     * Clear all search history.
     */
    @Query("DELETE FROM search_history")
    void clearHistory();

    /**
     * Delete old entries.
     * @param olderThan Timestamp threshold
     */
    @Query("DELETE FROM search_history WHERE timestamp < :olderThan")
    void deleteOldEntries(long olderThan);

    /**
     * Get history count.
     * @return Number of history entries
     */
    @Query("SELECT COUNT(*) FROM search_history")
    int getHistoryCount();

    /**
     * Delete specific search by ID.
     * @param id The search ID
     */
    @Query("DELETE FROM search_history WHERE id = :id")
    void deleteSearch(int id);
}