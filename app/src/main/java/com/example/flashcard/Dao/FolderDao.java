package com.example.flashcard.Dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.entinies.FolderEntity;

import java.util.List;

@Dao
public interface FolderDao {
    @Insert
    void insertFolder(FolderEntity folder);

    @Query("SELECT * FROM folders")
    List<FolderEntity> getAllFolder();
    @Query("SELECT * FROM folders")
    LiveData<List<FolderEntity>> getAllFolderLiveData();
    @Update
    void updateFolder(FolderEntity course);
}
