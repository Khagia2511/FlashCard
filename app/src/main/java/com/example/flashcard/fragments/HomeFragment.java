package com.example.flashcard.fragments;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.flashcard.AppDatabase;
import com.example.flashcard.Dao.CourseDao;
import com.example.flashcard.R;
import com.example.flashcard.activities.CardActivity;
import com.example.flashcard.adapters.AddVocabularyAdapter;
import com.example.flashcard.adapters.CourseAdapter;
import com.example.flashcard.adapters.FolderAdapter;
import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.entinies.FolderEntity;
import com.example.flashcard.viewModel.CourseViewModel;
import com.example.flashcard.viewModel.FolderViewModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.Observer;
public class HomeFragment extends Fragment {
    private FirebaseUser currentUser;
    private FirebaseAuth mAuth;
    AppDatabase appDatabase;
    private CourseViewModel courseViewModel;
    private List<CourseEntity> dataList = new ArrayList<>();
    private RecyclerView recyclerView, recyclerView2;
    private CourseAdapter adapter;

    private FolderViewModel folderViewModel;
    private List<FolderEntity> folderEntityList = new ArrayList<>();

    private FolderAdapter folderAdapter;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        appDatabase = Room.databaseBuilder(requireContext(), AppDatabase.class, "app_database").build();
        courseViewModel = new ViewModelProvider(this).get(CourseViewModel.class);
        FirebaseFirestore.getInstance().collection("Topic")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                CourseEntity topic = document.toObject(CourseEntity.class);
//                                if (!isTopicExist(topic)) {
//                                    courseViewModel.insertCourse(topic);
//                                }
                                dataList.add(topic);

                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            // Xử lý khi có lỗi
                            Log.d("Firestore", "Error getting documents: ", task.getException());
                        }
                    }
                });
        FirebaseFirestore.getInstance().collection("Folder")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                FolderEntity folderEntity = document.toObject(FolderEntity.class);
                                folderEntityList.add(folderEntity);

                            }
                            folderAdapter.notifyDataSetChanged();
                        } else {
                            // Xử lý khi có lỗi
                            Log.d("Firestore", "Error getting documents: ", task.getException());
                        }
                    }
                });
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        recyclerView = view.findViewById(R.id.horizontalRecyclerView);
        recyclerView2 = view.findViewById(R.id.horizontalRecyclerView2);
//        courseViewModel.getAllCourses().observe(getViewLifecycleOwner(), new Observer<List<CourseEntity>>() {
//            @Override
//            public void onChanged(List<CourseEntity> courseEntities) {
//                dataList.clear();
//                dataList.addAll(courseEntities);
//                adapter.notifyDataSetChanged();
//            }
//        });


        adapter = new CourseAdapter(dataList, getActivity());
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        adapter.setOnItemClickListener(new CourseAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                adapter.setSelectedPosition(position);
                adapter.clearSelectedPosition();
                CourseEntity selectedCourse = dataList.get(position);
                Intent intent = new Intent(requireContext(), CardActivity.class);
                intent.putExtra("selectedCourse", selectedCourse);
                startActivity(intent);;
            }


        });



//        folderViewModel = new ViewModelProvider(this).get(FolderViewModel.class);
//        folderViewModel.getAllFolders().observe(getViewLifecycleOwner(), new Observer<List<FolderEntity>>() {
//            @Override
//            public void onChanged(List<FolderEntity> folderEntities) {
//                folderEntityList.clear();
//                folderEntityList.addAll(folderEntities);
//                folderAdapter.notifyDataSetChanged();
//            }
//
//
//        });
        folderAdapter = new FolderAdapter(folderEntityList, getActivity());
        LinearLayoutManager layoutManager2 = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        recyclerView2.setLayoutManager(layoutManager2);
        recyclerView2.setAdapter(folderAdapter);
        folderAdapter.setOnItemClickListener(new FolderAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                folderAdapter.setSelectedPosition(position);
                folderAdapter.clearSelectedPosition();



            }




        });




        return view;
    }

    @Override
    public void onDestroyView() {
        if (appDatabase != null) {
            appDatabase.close();
        }

        super.onDestroyView();
    }
    private boolean isTopicExist(CourseEntity topic) {
        // Lấy tất cả các chủ đề từ Room database
        List<CourseEntity> allTopics = courseViewModel.getAllCourses().getValue();

        // Kiểm tra xem chủ đề đã tồn tại trong danh sách hay chưa
        return allTopics != null && allTopics.contains(topic);
    }
}