package com.example.flashcard.repositories;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import com.example.flashcard.AppDatabase;
import com.example.flashcard.Dao.CourseDao;
import com.example.flashcard.Dao.FolderDao;
import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.entinies.FolderEntity;

import java.util.List;

public class FolderRepository {
    private FolderDao folderDao;
    private LiveData<List<FolderEntity>> allFolders;

    public FolderRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        folderDao = database.folderDao();
        allFolders = folderDao.getAllFolderLiveData();
    }

    public LiveData<List<FolderEntity>> getAllFolders() {
        return allFolders;
    }

    public void insertFolder(FolderEntity folderEntity) {
        // Thực hiện việc thêm khóa học vào cơ sở dữ liệu
        new FolderRepository.InsertFolderAsyncTask(folderDao).execute(folderEntity);
    }
    public void updateFolder(FolderEntity folderEntity) {
        // Thực hiện việc cập nhật thông tin của folderEntity vào cơ sở dữ liệu
        new UpdateFolderAsyncTask(folderDao).execute(folderEntity);
    }
    public static class InsertFolderAsyncTask extends AsyncTask<FolderEntity, Void, Void> {
        private FolderDao folderDao;

        public InsertFolderAsyncTask(FolderDao folderDao) {
            this.folderDao = folderDao;
        }

        @Override
        protected Void doInBackground(FolderEntity... folderEntities) {
            folderDao.insertFolder(folderEntities[0]);
            return null;
        }
    }
    public static class UpdateFolderAsyncTask extends AsyncTask<FolderEntity, Void, Void> {
        private FolderDao folderDao;

        public UpdateFolderAsyncTask(FolderDao folderDao) {
            this.folderDao = folderDao;
        }

        @Override
        protected Void doInBackground(FolderEntity... folderEntities) {
            folderDao.updateFolder(folderEntities[0]);
            return null;
        }
    }
}
