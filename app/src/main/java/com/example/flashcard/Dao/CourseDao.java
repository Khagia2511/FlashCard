package com.example.flashcard.Dao;


import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.flashcard.entinies.CourseEntity;

import java.util.List;

@Dao
public interface CourseDao {
    @Insert
    Long insert(CourseEntity courseEntity);
    @Insert
    void insertCourse(CourseEntity course);
    @Delete
    void delete(CourseEntity course);

    @Query("DELETE FROM courses")
    void deleteAll();
    @Query("SELECT * FROM courses")
    List<CourseEntity> getAllCourses();
    @Query("SELECT * FROM courses")
    LiveData<List<CourseEntity>> getAllCoursesLiveData();
    @Update
    void updateCourse(CourseEntity course);
}
