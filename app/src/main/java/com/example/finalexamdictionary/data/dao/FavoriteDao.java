package com.example.finalexamdictionary.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.finalexamdictionary.data.entity.FavoriteEntity;
import com.example.finalexamdictionary.data.entity.TermEntity;

import java.util.List;

/**
 * DAO for favorite/bookmarked terms.
 */
@Dao
public interface FavoriteDao {

    /**
     * Add a term to favorites.
     * @param favorite The favorite entity to insert
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertFavorite(FavoriteEntity favorite);

    /**
     * Remove a term from favorites.
     * @param favorite The favorite entity to delete
     */
    @Delete
    void deleteFavorite(FavoriteEntity favorite);

    /**
     * Remove a term from favorites by term ID.
     * @param termId The term ID to remove
     */
    @Query("DELETE FROM favorites WHERE term_id = :termId")
    void deleteFavoriteByTermId(int termId);

    /**
     * Get all favorite terms joined with term data.
     * @return LiveData list of favorite terms
     */
    @Query("SELECT t.* FROM dictionary t INNER JOIN favorites f ON t.id = f.term_id ORDER BY f.timestamp DESC")
    LiveData<List<TermEntity>> getAllFavorites();

    /**
     * Get all favorite terms as a list (non-reactive).
     * @return List of favorite terms
     */
    @Query("SELECT t.* FROM dictionary t INNER JOIN favorites f ON t.id = f.term_id ORDER BY f.timestamp DESC")
    List<TermEntity> getAllFavoritesList();

    /**
     * Check if a term is in favorites.
     * @param termId The term ID to check
     * @return true if favorited
     */
    @Query("SELECT COUNT(*) > 0 FROM favorites WHERE term_id = :termId")
    boolean isFavorite(int termId);

    /**
     * Get favorite count.
     * @return Number of favorites
     */
    @Query("SELECT COUNT(*) FROM favorites")
    int getFavoriteCount();

    /**
     * Clear all favorites.
     */
    @Query("DELETE FROM favorites")
    void clearAllFavorites();
}