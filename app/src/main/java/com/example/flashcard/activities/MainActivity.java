package com.example.flashcard.activities;

import static android.content.ContentValues.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.flashcard.AppDatabase;
import com.example.flashcard.Dao.CourseDao;
import com.example.flashcard.Dao.FolderDao;
import com.example.flashcard.R;
import com.example.flashcard.adapters.AddVocabularyAdapter;
import com.example.flashcard.databinding.ActivityMainBinding;
import com.example.flashcard.entinies.FolderEntity;
import com.example.flashcard.entinies.VocabularyEntity;
import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.fragments.HomeFragment;
import com.example.flashcard.fragments.LibraryFragment;
import com.example.flashcard.fragments.AnswersFragment;
import com.example.flashcard.fragments.ProfileFragment;
import com.example.flashcard.repositories.FolderRepository;
import com.example.flashcard.utils.VietnameseWordGenerator;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private FirebaseUser currentUser;
    private FirebaseAuth mAuth;
    AppDatabase appDatabase;
    ActivityMainBinding binding;
    private AlertDialog alertDialog;
    BottomNavigationView bottomNavigationView;

    private List<VocabularyEntity> dataList = new ArrayList<>();
    private RecyclerView recyclerView;
    private AddVocabularyAdapter adapter;
    private Toolbar toolbar;
    private Spinner spinner;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setBackground(null);
        replaceFragment(new HomeFragment());


        binding.bottomNavigationView.setOnItemSelectedListener(item -> {

            if(item.getItemId() == R.id.home){
                replaceFragment(new HomeFragment());
            }
            else if(item.getItemId() == R.id.answers){
                replaceFragment(new AnswersFragment());
            }
            else if(item.getItemId() == R.id.profile){
                replaceFragment(new ProfileFragment());
            }
            else if(item.getItemId() == R.id.library){
                replaceFragment(new LibraryFragment());
            }


            return true;
        });

        binding.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showBottomDialog();
            }
        });

    }
    private  void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }

    private void showBottomDialog() {
        dataList.clear();
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.bottomsheetlayout);

        LinearLayout topicLayout = dialog.findViewById(R.id.layoutTopic);
        LinearLayout folderLayout = dialog.findViewById(R.id.layoutFolder);
        LinearLayout classLayout = dialog.findViewById(R.id.layoutClass);

        topicLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                final Dialog dialogAddTopic = new Dialog(MainActivity.this);
                dialogAddTopic.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialogAddTopic.setContentView(R.layout.add_topic);
                TextView done = dialogAddTopic.findViewById(R.id.done);
                toolbar = dialogAddTopic.findViewById(R.id.toolbar);
                toolbar.setTitle("");
                setSupportActionBar(toolbar);
                spinner = dialogAddTopic.findViewById(R.id.spinnerOptions);
                String[] spinnerOptions = {"Chỉ mình tôi", "Mọi người"};
                ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_spinner_item, spinnerOptions);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinner.setAdapter(spinnerAdapter);
                EditText tittle = dialogAddTopic.findViewById(R.id.topic_tittle);
                EditText decription = dialogAddTopic.findViewById(R.id.topic_description);
                ImageView imageView = dialogAddTopic.findViewById(R.id.setting);
                imageView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final Dialog dialog1 = new Dialog(MainActivity.this);
                        dialog1.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog1.setContentView(R.layout.setting);
                        TextView x = dialog1.findViewById(R.id.back);
                        TextView done = dialog1.findViewById(R.id.done);

                        x.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dialog1.dismiss();
                            }
                        });
                        done.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dialog1.dismiss();
                            }
                        });

                        dialog1.show();
                        dialog1.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                        dialog1.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                        dialog1.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                        dialog1.getWindow().setGravity(Gravity.BOTTOM);
                    }
                });

                recyclerView = dialogAddTopic.findViewById(R.id.recyclerView);
                recyclerView.setLayoutManager(new LinearLayoutManager(MainActivity.this));

                adapter = new AddVocabularyAdapter(dataList);
                recyclerView.setAdapter(adapter);
                adapter.notifyDataSetChanged();
                registerForContextMenu(recyclerView);
                adapter.setOnItemLongClickListener(new AddVocabularyAdapter.OnItemLongClickListener() {
                    @Override
                    public void onItemLongClick(View view, int position) {
                        adapter.setSelectedPosition(position);
                        adapter.clearSelectedPosition();
                        recyclerView.setOnCreateContextMenuListener(new View.OnCreateContextMenuListener() {
                            @Override
                            public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
                                MenuInflater inflater = getMenuInflater();
                                inflater.inflate(R.menu.context_menu, menu);

                                MenuItem removeItem = menu.findItem(R.id.menu_delete);
                                removeItem.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
                                    @Override
                                    public boolean onMenuItemClick(MenuItem item) {
                                        dataList.remove(position);
                                        adapter.notifyDataSetChanged();
                                        return true;
                                    }
                                });

                                MenuItem editMenuItem = menu.findItem(R.id.menu_edit);
                                editMenuItem.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
                                    @Override
                                    public boolean onMenuItemClick(MenuItem item) {

                                        return true;
                                    }
                                });
                            }
                        });
                        view.showContextMenu();
                    }
                });
                Button add = dialogAddTopic.findViewById(R.id.add);
                add.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showAddCourseDialog();
                    }
                });
                done.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (dataList.size() < 2) {
                            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                            builder.setMessage("Bạn phải điền tối thieu hai thuật ngữ mới được lưu vào học phần.")
                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            dialog.dismiss();
                                        }
                                    });
                            AlertDialog alertDialog = builder.create();
                            alertDialog.show();

                        } else {
                            String chude = String.valueOf(tittle.getText());
                            CourseEntity newCourseEntity = new CourseEntity();
                            newCourseEntity.setTittle(chude);

                            Date currentDate = new Date();
                            newCourseEntity.setCreated(currentDate);
                            newCourseEntity.setDescription(String.valueOf(decription.getText()));
                            newCourseEntity.setCards(dataList);
                            newCourseEntity.setUser_image(currentUser.getPhotoUrl().toString());
                            newCourseEntity.setUsername(currentUser.getDisplayName());
                            String selectedOption = spinner.getSelectedItem().toString();
                            appDatabase = Room.databaseBuilder(MainActivity.this, AppDatabase.class, "app_database").build();
                            CourseDao courseDao = appDatabase.courseDao();
                            if (selectedOption.equals("Chỉ mình tôi")) {
                                InsertCourseAsyncTask task = new InsertCourseAsyncTask(courseDao, newCourseEntity);
                                task.execute();


                                FirebaseFirestore db = FirebaseFirestore.getInstance();
                                DocumentReference documentRef = db.collection("Topic").document(newCourseEntity.getTittle());
                                documentRef.set(newCourseEntity)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void aVoid) {

                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Log.w(TAG, "Error adding document", e);
                                            }
                                        });

                                dialogAddTopic.dismiss();
                                replaceFragment(new HomeFragment());
                            } else if (selectedOption.equals("Mọi người")) {
//                                InsertCourseAsyncTask task = new InsertCourseAsyncTask(courseDao, newCourseEntity);
//                                task.execute();
                                HashMap<String, Object> hashMap = new HashMap<>();
                                hashMap.put("tittle", newCourseEntity.getTittle());
                                hashMap.put("created",newCourseEntity.getCreated());
                                hashMap.put("username",newCourseEntity.getUsername());
                                hashMap.put("user_image", newCourseEntity.getUser_image());
                                hashMap.put("description",newCourseEntity.getDescription());
                                hashMap.put("vocabularies",newCourseEntity.getVocabularies());
                                FirebaseFirestore.getInstance().collection("Topic")
                                        .document(currentUser.getUid()).set(hashMap)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if(task.isSuccessful()){
                                                    Log.d("success","ok");
                                                }
                                                else {
                                                    Log.d("failure","error");

                                                }
                                            }
                                        });
                                dialogAddTopic.dismiss();
                                replaceFragment(new HomeFragment());

                            }

                        }
                    }
                });

                dialogAddTopic.show();
                dialogAddTopic.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                dialogAddTopic.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialogAddTopic.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                dialogAddTopic.getWindow().setGravity(Gravity.BOTTOM);
            }
        });

        folderLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                final Dialog dialogFolder = new Dialog(MainActivity.this);
                dialogFolder.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialogFolder.setContentView(R.layout.add_folder);
                TextView done = dialogFolder.findViewById(R.id.done);
                TextView x = dialogFolder.findViewById(R.id.back);
                TextView folderName = dialogFolder.findViewById(R.id.folder_name);
                TextView folderDescription = dialogFolder.findViewById(R.id.folder_description);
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
                            FolderEntity folderEntity = new FolderEntity();
                            folderEntity.setName(foldername);
                            folderEntity.setUser_name(currentUser.getDisplayName());
                            folderEntity.setDescription(description);
                            folderEntity.setUser_image(currentUser.getPhotoUrl().toString());
//                            appDatabase = Room.databaseBuilder(MainActivity.this, AppDatabase.class, "app_database").build();
//                            FolderDao folderDao = appDatabase.folderDao();
//                            FolderRepository.InsertFolderAsyncTask task = new FolderRepository.InsertFolderAsyncTask(folderDao);
//                            task.execute(folderEntity);

//                            HashMap<String, Object> hashMap = new HashMap<>();
//                            hashMap.put("tittle", folderEntity.getName());
//                            hashMap.put("courses",folderEntity.getCourseEntityLíst());
//                            hashMap.put("user_image",folderEntity.getUser_image());
//                            hashMap.put("username", folderEntity.getUser_name());
//                            hashMap.put("description",folderEntity.getDescription());

                            FirebaseFirestore db = FirebaseFirestore.getInstance();
                            DocumentReference documentRef = db.collection("Folder").document(folderEntity.getName());
                            documentRef.set(folderEntity)
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {

                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.w(TAG, "Error adding document", e);
                                        }
                                    });
                            replaceFragment(new HomeFragment());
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

        classLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                dialog.dismiss();
                Toast.makeText(MainActivity.this,"Go live is Clicked",Toast.LENGTH_SHORT).show();

            }
        });


        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        dialog.getWindow().setGravity(Gravity.BOTTOM);

    }
    private void showAddCourseDialog() {
        // Tạo Dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_course, null);
        builder.setView(dialogView);

        // Ánh xạ các thành phần trong Dialog
        EditText terminologyEditText = dialogView.findViewById(R.id.terminology);
        EditText defineEditText = dialogView.findViewById(R.id.define);
        Button addButton = dialogView.findViewById(R.id.add);

        // Thiết lập sự kiện khi nhấn nút "Add" trong Dialog
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Lấy dữ liệu từ EditText
                String terminology = terminologyEditText.getText().toString();
                String define = defineEditText.getText().toString();

                // Kiểm tra xem có dữ liệu hay không
                if (!terminology.isEmpty() && !define.isEmpty()) {
                    // Tạo mới Course và thêm vào danh sách
                    VocabularyEntity newVocabularyEntity = new VocabularyEntity();
                    newVocabularyEntity.setTerminology(terminology);
                    newVocabularyEntity.setDefine(define);
                    dataList.add(newVocabularyEntity);

                    // Cập nhật RecyclerView
                    adapter.notifyDataSetChanged();

                    // Đóng Dialog
                    alertDialog.dismiss();
                } else {
                    Toast.makeText(MainActivity.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                }
            }
        });


        alertDialog = builder.create();
        alertDialog.show();
    }
    class InsertCourseAsyncTask extends AsyncTask<Void, Void, Void> {
        private CourseDao courseDao;
        private CourseEntity newCourse;

        public InsertCourseAsyncTask(CourseDao courseDao, CourseEntity newCourse) {
            this.courseDao = courseDao;
            this.newCourse = newCourse;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            // Thêm Course mới vào cơ sở dữ liệu
            courseDao.insertCourse(newCourse);
            return null;
        }
    }
    @Override
    protected void onDestroy() {
        // Đóng appDatabase khi không cần sử dụng nữa
        if (appDatabase != null) {
            appDatabase.close();
        }

        super.onDestroy();
    }
}