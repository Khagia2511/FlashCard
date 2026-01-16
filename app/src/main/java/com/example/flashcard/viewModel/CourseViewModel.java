package com.example.flashcard.viewModel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.flashcard.AppDatabase;
import com.example.flashcard.Dao.CourseDao;

import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.repositories.CourseRepository;

import java.util.List;

public class CourseViewModel extends AndroidViewModel {
    private CourseRepository repository;
    private LiveData<List<CourseEntity>> allCourses;

    public CourseViewModel(Application application) {
        super(application);
        repository = new CourseRepository(application);
        allCourses = repository.getAllCourses();
    }

    public LiveData<List<CourseEntity>> getAllCourses() {
        return allCourses;
    }

    public void insertCourse(CourseEntity courseEntity) {
        repository.insertCourse(courseEntity);
    }
    public void updateCourse(CourseEntity courseEntity){
        repository.updateCourse(courseEntity);
    }
}
