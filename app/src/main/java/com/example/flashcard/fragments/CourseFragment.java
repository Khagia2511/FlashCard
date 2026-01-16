package com.example.flashcard.fragments;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.flashcard.AppDatabase;
import com.example.flashcard.R;
import com.example.flashcard.activities.CardActivity;
import com.example.flashcard.adapters.CourseAdapter;
import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.viewModel.CourseViewModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;


public class CourseFragment extends Fragment {
    AppDatabase appDatabase;
    private CourseViewModel courseViewModel;
    private List<CourseEntity> dataList = new ArrayList<>();
    private RecyclerView recyclerView;
    private CourseAdapter adapter;


    public CourseFragment() {
        // Required empty public constructor
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.fragment_course, container, false);
        recyclerView = view.findViewById(R.id.horizontalRecyclerView);
        appDatabase = Room.databaseBuilder(requireContext(), AppDatabase.class, "app_database").build();
//        courseViewModel = new ViewModelProvider(this).get(CourseViewModel.class);
//        courseViewModel.getAllCourses().observe(getViewLifecycleOwner(), new Observer<List<CourseEntity>>() {
//            @Override
//            public void onChanged(List<CourseEntity> courses) {
//                dataList.clear();
//                dataList.addAll(courses);
//                Log.d("RecyclerView", "DataList size: " + dataList.size());
//                adapter.notifyDataSetChanged();
//            }
//        });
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
        adapter = new CourseAdapter(dataList, getActivity());
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);

        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        adapter.notifyDataSetChanged();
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
        adapter.setOnItemLongClickListener(new CourseAdapter.OnItemLongClickListener() {
            @Override
            public void onItemLongClick(View view, int position) {
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setTitle("Xác nhận xóa");
                builder.setMessage("Bạn có chắc chắn muốn xóa học phần này?");

                builder.setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        FirebaseFirestore.getInstance().collection("Topic").document(dataList.get(position).getTittle())
                                .delete()
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        dataList.remove(position);
                                        adapter.notifyDataSetChanged();
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        // Xử lý khi xảy ra lỗi
                                    }
                                });
                    }
                });

                builder.setNegativeButton("Chỉnh sửa", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });

                builder.create().show();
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
}