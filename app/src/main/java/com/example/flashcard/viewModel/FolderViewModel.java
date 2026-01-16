package com.example.flashcard.viewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.entinies.FolderEntity;
import com.example.flashcard.repositories.CourseRepository;
import com.example.flashcard.repositories.FolderRepository;

import java.util.List;

public class FolderViewModel extends AndroidViewModel {
    private FolderRepository folderRepository;
    private LiveData<List<FolderEntity>> allFolders;
    public FolderViewModel(@NonNull Application application) {
        super(application);
        folderRepository = new FolderRepository(application);
        allFolders = folderRepository.getAllFolders();
    }
    public LiveData<List<FolderEntity>> getAllFolders() {
        return allFolders;
    }
}
