package com.example.flashcard;


import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.flashcard.Dao.CourseDao;
import com.example.flashcard.Dao.FolderDao;
import com.example.flashcard.Dao.VocabularyDao;
import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.entinies.FolderEntity;
import com.example.flashcard.entinies.VocabularyEntity;
import com.example.flashcard.onverters.Converters;

@Database(entities = {VocabularyEntity.class, CourseEntity.class, FolderEntity.class}, version = 7, exportSchema = false)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;
    public abstract VocabularyDao vocabularyDao();
    public abstract CourseDao courseDao();
    public abstract FolderDao folderDao();
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "app_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}