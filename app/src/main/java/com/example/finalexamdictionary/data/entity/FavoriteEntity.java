package com.example.finalexamdictionary.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity representing a favorite/bookmarked term.
 */
@Entity(
    tableName = "favorites",
    foreignKeys = @ForeignKey(
        entity = TermEntity.class,
        parentColumns = "id",
        childColumns = "term_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("term_id")}
)
public class FavoriteEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "term_id")
    private int termId;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    public FavoriteEntity() {
    }

    @Ignore
    public FavoriteEntity(int termId) {
        this.termId = termId;
        this.timestamp = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTermId() {
        return termId;
    }

    public void setTermId(int termId) {
        this.termId = termId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}