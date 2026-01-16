package com.example.flashcard.fragments;

import static android.content.ContentValues.TAG;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.flashcard.AppDatabase;
import com.example.flashcard.R;
import com.example.flashcard.activities.CardActivity;
import com.example.flashcard.activities.MainActivity;
import com.example.flashcard.adapters.CourseAdapter;
import com.example.flashcard.adapters.FolderAdapter;
import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.entinies.FolderEntity;
import com.example.flashcard.viewModel.FolderViewModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public class FolderFragment extends Fragment {

    AppDatabase appDatabase;
    private FolderViewModel folderViewModel;
    private List<FolderEntity> dataList = new ArrayList<>();
    private RecyclerView recyclerView;
    private FolderAdapter adapter;

    private ImageView back, edit;
    private RecyclerView recyclerView2;
    private List<CourseEntity> dataList2 = new ArrayList<>();
    private CourseAdapter courseAdapter;
    private FolderEntity folder;

    ImageView back2;
    TextView done2;
    RecyclerView recyclerVieww;
    List<CourseEntity> dataListss = new ArrayList<>();
    CourseAdapter courseAdapterss;
//        folderViewModel.getAllFolders().observe(getViewLifecycleOwner(), new Observer<List<FolderEntity>>() {
//            @Override
//            public void onChanged(List<FolderEntity> folderEntities) {
//                dataList.clear();
//                dataList.addAll(folderEntities);
//                Log.d("RecyclerView", "DataList size: " + dataList.size());
//                adapter.notifyDataSetChanged();
//            }
//
//
//
//        });

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_folder, container, false);
        recyclerView = view.findViewById(R.id.horizontalRecyclerView2);
        appDatabase = Room.databaseBuilder(requireContext(), AppDatabase.class, "app_database").build();
        folderViewModel = new ViewModelProvider(this).get(FolderViewModel.class);
        FirebaseFirestore.getInstance().collection("Folder")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                FolderEntity folderEntity = document.toObject(FolderEntity.class);
                                dataList.add(folderEntity);

                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            // Xử lý khi có lỗi
                            Log.d("Firestore", "Error getting documents: ", task.getException());
                        }
                    }
                });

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
                                dataListss.add(topic);

                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            // Xử lý khi có lỗi
                            Log.d("Firestore", "Error getting documents: ", task.getException());
                        }
                    }
                });
        adapter = new FolderAdapter(dataList, getActivity());
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        adapter.setOnItemClickListener(new FolderAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                adapter.setSelectedPosition(position);
                adapter.clearSelectedPosition();
                FolderEntity folderEntity = dataList.get(position);
                final Dialog dialog = new Dialog(getContext());
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setContentView(R.layout.activity_folder);
                back = dialog.findViewById(R.id.back);
                edit = dialog.findViewById(R.id.edit);
                recyclerView2 = dialog.findViewById(R.id.recyclerView);
                back.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
                dataList2 = folderEntity.getCourseEntityLíst();
                courseAdapter = new CourseAdapter(dataList2, getContext());
                LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
                recyclerView2.setLayoutManager(layoutManager);
                recyclerView2.setAdapter(courseAdapter);
                courseAdapter.setOnItemClickListener(new CourseAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, int position) {
                        CourseEntity selectedCourse = dataList2.get(position);
                        Intent intent = new Intent(getContext(), CardActivity.class);
                        intent.putExtra("selectedCourse", selectedCourse);
                        startActivity(intent);;
                    }


                });
                edit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final Dialog dialog2 = new Dialog(getContext());
                        dialog2.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog2.setContentView(R.layout.add_course_to_folder);

                        back2 = dialog2.findViewById(R.id.back);
                        done2 = dialog2.findViewById(R.id.edit);
                        recyclerVieww = dialog2.findViewById(R.id.recyclerView);
                        back2.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dialog2.dismiss();
                            }
                        });
                        courseAdapterss = new CourseAdapter(dataListss, getContext());
                        LinearLayoutManager layoutManagerr = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
                        recyclerVieww.setLayoutManager(layoutManagerr);
                        recyclerVieww.setAdapter(courseAdapterss);
                        courseAdapterss.setOnItemClickListener(new CourseAdapter.OnItemClickListener() {
                            @Override
                            public void onItemClick(View view, int position) {
                                view.setBackground(getResources().getDrawable(R.drawable.button_background_2));
                                if (folderEntity.getCourseEntityLíst() == null) {
                                    folderEntity.setCourseEntityLíst(new ArrayList<>());
                                }
                                folderEntity.getCourseEntityLíst().add(dataListss.get(position));
                                List<CourseEntity> courseEntityLíst = folderEntity.getCourseEntityLíst();
                                FirebaseFirestore db = FirebaseFirestore.getInstance();
                                DocumentReference documentRef = db.collection("Folder")
                                        .document(folderEntity.getName());


                                HashMap<String, Object> updates = new HashMap<>();
                                updates.put("courseEntityLíst", courseEntityLíst);
                                documentRef.update(updates)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void aVoid) {

                                                Log.d("Firestore", "DocumentSnapshot successfully updated!");
                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                // Xử lý khi có lỗi
                                                Log.w("Firestore", "Error updating document", e);
                                            }
                                        });
                                courseAdapter.notifyDataSetChanged();

                            }


                        });
                        done2.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Fragment newFragment = new FolderFragment();
                                FragmentManager fragmentManager = getParentFragmentManager();
                                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                                fragmentTransaction.replace(R.id.frame_layout, newFragment);
                                fragmentTransaction.addToBackStack(null);
                                fragmentTransaction.commit();
                                dialog.dismiss();
                                dialog2.dismiss();
                            }
                        });


                        dialog2.show();
                        dialog2.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                        dialog2.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                        dialog2.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                        dialog2.getWindow().setGravity(Gravity.BOTTOM);

                    }
                });


                dialog.show();
                dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                dialog.getWindow().setGravity(Gravity.BOTTOM);

            }



        });
        adapter.setOnItemLongClickListener(new FolderAdapter.OnItemLongClickListener() {
            @Override
            public void onItemLongClick(View view, int position) {
                FolderEntity folderEntity = dataList.get(position);
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setTitle("Xác nhận xóa");
                builder.setMessage("Bạn có chắc chắn muốn xóa thư muc này?");

                builder.setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        FirebaseFirestore.getInstance().collection("Folder")
                                .document(folderEntity.getName())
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
                        final Dialog dialogFolder = new Dialog(getContext());
                        dialogFolder.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialogFolder.setContentView(R.layout.add_folder);
                        TextView done = dialogFolder.findViewById(R.id.done);
                        TextView x = dialogFolder.findViewById(R.id.back);
                        TextView folderName = dialogFolder.findViewById(R.id.folder_name);
                        folderName.setText(dataList.get(position).getName());
                        TextView folderDescription = dialogFolder.findViewById(R.id.folder_description);
                        folderDescription.setText(dataList.get(position).getDescription());
                        x.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dialogFolder.dismiss();
                            }
                        });
                        done.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String foldername = String.valueOf(folderName.getText());
                                String description = String.valueOf(folderDescription.getText());
                                if(TextUtils.isEmpty(foldername)){
                                    folderName.setError("Vui lòng nhập tên thư mục");
                                }else {
                                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                                    DocumentReference documentRef = db.collection("Folder")
                                            .document(dataList.get(position).getName());


                                    HashMap<String, Object> updates = new HashMap<>();
                                    updates.put("description", description);
                                    documentRef.update(updates)
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void aVoid) {

                                                    Log.d("Firestore", "DocumentSnapshot successfully updated!");
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    // Xử lý khi có lỗi
                                                    Log.w("Firestore", "Error updating document", e);
                                                }
                                            });
                                    dialogFolder.dismiss();

                                }
                            }
                        });
                        dialogFolder.show();
                        dialogFolder.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                        dialogFolder.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                        dialogFolder.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                        dialogFolder.getWindow().setGravity(Gravity.BOTTOM);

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