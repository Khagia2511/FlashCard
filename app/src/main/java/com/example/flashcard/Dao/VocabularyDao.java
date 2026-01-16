package com.example.flashcard.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.flashcard.entinies.VocabularyEntity;

import java.util.List;

@Dao
public interface VocabularyDao {
    @Insert
    void insert(VocabularyEntity vocabularyEntity);

    @Query("SELECT * FROM vocabulary")
    List<VocabularyEntity> getAllVocabularies();
}