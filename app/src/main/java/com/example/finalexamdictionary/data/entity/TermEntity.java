package com.example.finalexamdictionary.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Room Entity representing a dictionary term.
 * Uses COLLATE NOCASE for case-insensitive matching on the term field.
 */
@Entity(
    tableName = "dictionary",
    indices = {@Index(value = "term", unique = true)}
)
public class TermEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "term", collate = ColumnInfo.NOCASE)
    private String term;

    @ColumnInfo(name = "phonetic")
    private String phonetic;

    @ColumnInfo(name = "definition")
    private String definition;

    @ColumnInfo(name = "category")
    private String category;

    @ColumnInfo(name = "example_usage")
    private String exampleUsage;

    public TermEntity() {
    }

    @Ignore
    public TermEntity(String term, String definition, String category) {
        this.term = term;
        this.definition = definition;
        this.category = category;
    }

    @Ignore
    public TermEntity(String term, String phonetic, String definition, String category) {
        this.term = term;
        this.phonetic = phonetic;
        this.definition = definition;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public String getPhonetic() {
        return phonetic;
    }

    public void setPhonetic(String phonetic) {
        this.phonetic = phonetic;
    }

    public String getDefinition() {
        return definition;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getExampleUsage() {
        return exampleUsage;
    }

    public void setExampleUsage(String exampleUsage) {
        this.exampleUsage = exampleUsage;
    }

    @Override
    public String toString() {
        return "TermEntity{" +
                "id=" + id +
                ", term='" + term + '\'' +
                ", phonetic='" + phonetic + '\'' +
                ", definition='" + definition + '\'' +
                ", category='" + category + '\'' +
                ", exampleUsage='" + exampleUsage + '\'' +
                '}';
    }
}
