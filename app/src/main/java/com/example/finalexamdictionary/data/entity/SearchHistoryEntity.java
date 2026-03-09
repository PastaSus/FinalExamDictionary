package com.example.finalexamdictionary.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Entity representing a search history entry.
 */
@Entity(tableName = "search_history")
public class SearchHistoryEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "query")
    private String query;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    @ColumnInfo(name = "result_count")
    private int resultCount;

    public SearchHistoryEntity() {
    }

    @Ignore
    public SearchHistoryEntity(String query, int resultCount) {
        this.query = query;
        this.resultCount = resultCount;
        this.timestamp = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public int getResultCount() {
        return resultCount;
    }

    public void setResultCount(int resultCount) {
        this.resultCount = resultCount;
    }
}