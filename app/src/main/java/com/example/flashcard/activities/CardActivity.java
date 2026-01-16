package com.example.flashcard.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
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
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.flashcard.AppDatabase;
import com.example.flashcard.Dao.CourseDao;
import com.example.flashcard.R;
import com.example.flashcard.SoundManager;
import com.example.flashcard.adapters.AddVocabularyAdapter;
import com.example.flashcard.adapters.CardAdapter;
import com.example.flashcard.adapters.CourseAdapter;
import com.example.flashcard.adapters.VocabularyAdapter;
import com.example.flashcard.entinies.Answer;
import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.entinies.VocabularyEntity;
import com.example.flashcard.fragments.HomeFragment;
import com.example.flashcard.repositories.CourseRepository;
import com.example.flashcard.repositories.FolderRepository;
import com.example.flashcard.utils.EnglishWordGenerator;
import com.example.flashcard.utils.VietnameseWordGenerator;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import org.checkerframework.checker.units.qual.C;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CardActivity extends AppCompatActivity{
    private List<VocabularyEntity> dataList = new ArrayList<>();
    private RecyclerView recyclerView, recyclerView2;
    private Button answer1,answer2,answer3,answer4;
    private TextView question,score,questionNumber;

    private RecyclerView recyclerView3;
    private AddVocabularyAdapter addVocabularyAdapter;
    private AlertDialog alertDialog;
    private Toolbar toolbar;
    private ImageView back, edit;
    private TextView tittle;
    private RelativeLayout test, remember_card;
    private TextView chechkout1,checkout2;
    private VocabularyAdapter vocabularyAdapter;
    private CardAdapter adapter;
    ProgressBar progressBar;
    int currentIndex;
    AppDatabase appDatabase;
    int mscore=0;
    int qn=1;
    int PROGRESS_BAR ;
    private Spinner spinner;
    private Answer[] questionBank;
    String CurrentQuestion,CurrentOptionA,CurrentOptionB,CurrentOptionC,CurrentOptionD;
    CourseEntity course;

    public CardActivity() {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card);
        remember_card =findViewById(R.id.memory_card);
        edit = findViewById(R.id.edit);
        tittle = findViewById(R.id.tittle);
        back = findViewById(R.id.back);
        test = findViewById(R.id.test);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(CardActivity.this,MainActivity.class));
            }
        });
        recyclerView2 = findViewById(R.id.recyclerView2);
        recyclerView = findViewById(R.id.recyclerView);
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("selectedCourse")) {
            CourseEntity selectedCourse = intent.getParcelableExtra("selectedCourse");
            course = selectedCourse;
            dataList = selectedCourse.getVocabularies();
            tittle.setText(selectedCourse.getTittle());
        }

        adapter = new CardAdapter(dataList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(CardActivity.this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        vocabularyAdapter = new VocabularyAdapter(dataList, getApplicationContext());
        recyclerView2.setLayoutManager(new LinearLayoutManager(CardActivity.this));
        recyclerView2.setAdapter(vocabularyAdapter);
        test.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Dialog dialoga = new Dialog(CardActivity.this);
                dialoga.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialoga.setContentView(R.layout.quiz);
                ImageView X = dialoga.findViewById(R.id.back);
                Button startTest = dialoga.findViewById(R.id.bottomButton);
                Spinner spinner = dialoga.findViewById(R.id.spinnerOptions);
                String[] spinnerOptions = {"Thuật ngữ", "Định nghĩa"};
                ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(CardActivity.this, android.R.layout.simple_spinner_item, spinnerOptions);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinner.setAdapter(spinnerAdapter);

                X.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialoga.dismiss();
                    }
                });
                startTest.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String selectedOption = spinner.getSelectedItem().toString();
                        if (selectedOption.equals("Thuật ngữ")) {
                            final Dialog dialog = new Dialog(CardActivity.this);
                            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                            dialog.setContentView(R.layout.quiz_test);
                            ImageView x = dialog.findViewById(R.id.X);
                            x.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    dialog.dismiss();
                                    dialoga.dismiss();
                                }
                            });
                            answer1 = dialog.findViewById(R.id.answer1Button);
                            answer2 = dialog.findViewById(R.id.answer2Button);
                            answer3 = dialog.findViewById(R.id.answer3Button);
                            chechkout1= dialog.findViewById(R.id.selectoption);
                            questionNumber = dialog.findViewById(R.id.QuestionNumber);
                            checkout2= dialog.findViewById(R.id.CorrectAnswer);
                            PROGRESS_BAR = (int) Math.ceil(100/dataList.size());
                            answer4 = dialog.findViewById(R.id.answer4Button);
                            question = dialog.findViewById(R.id.question);
                            score = dialog.findViewById(R.id.score);
                            Answer[] questionBank = new Answer[dataList.size()];
                            progressBar = dialog.findViewById(R.id.progress_bar);

                            for(int i = 0; i<dataList.size(); i++){
                                List<String> answers = VietnameseWordGenerator.generateRandomVietnameseWords(3,dataList.get(i).getTerminology());
                                answers.add(dataList.get(i).getDefine());
                                Collections.shuffle(answers);
                                questionBank[i] = new Answer(answers.get(0), answers.get(1), answers.get(2), answers.get(3), dataList.get(i).getDefine(),dataList.get(i).getTerminology());
                            }

                            CurrentQuestion = questionBank[currentIndex].getQuestion();
                            System.out.println(CurrentQuestion);
                            question.setText(CurrentQuestion);
                            CurrentOptionA = questionBank[currentIndex].getOptionA();
                            answer1.setText(CurrentOptionA);
                            CurrentOptionB = questionBank[currentIndex].getOptionB();
                            answer2.setText(CurrentOptionB);
                            CurrentOptionC = questionBank[currentIndex].getOptionC();
                            answer3.setText(CurrentOptionC);
                            CurrentOptionD = questionBank[currentIndex].getOptionD();
                            answer4.setText(CurrentOptionD);

                            answer1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    checkAnswer(CurrentOptionA,questionBank);
                                    updateQuestion(questionBank,dialog,dialoga);

                                }
                            });
                            answer2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    checkAnswer(CurrentOptionB,questionBank);
                                    updateQuestion(questionBank,dialog,dialoga);

                                }
                            });
                            answer3.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    checkAnswer(CurrentOptionC,questionBank);
                                    updateQuestion(questionBank,dialog,dialoga);

                                }
                            });
                            answer4.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    checkAnswer(CurrentOptionD,questionBank);
                                    updateQuestion(questionBank,dialog,dialoga);

                                }
                            });



                            dialog.show();
                            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                            dialog.getWindow().setGravity(Gravity.BOTTOM);
                        } else if (selectedOption.equals("Định nghĩa")) {
                            final Dialog dialog = new Dialog(CardActivity.this);
                            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                            dialog.setContentView(R.layout.quiz_test);
                            ImageView x = dialog.findViewById(R.id.X);
                            x.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    dialog.dismiss();
                                }
                            });
                            answer1 = dialog.findViewById(R.id.answer1Button);
                            answer2 = dialog.findViewById(R.id.answer2Button);
                            answer3 = dialog.findViewById(R.id.answer3Button);
                            chechkout1= dialog.findViewById(R.id.selectoption);
                            questionNumber = dialog.findViewById(R.id.QuestionNumber);
                            checkout2= dialog.findViewById(R.id.CorrectAnswer);
                            PROGRESS_BAR = (int) Math.ceil(100/dataList.size());
                            answer4 = dialog.findViewById(R.id.answer4Button);
                            question = dialog.findViewById(R.id.question);
                            score = dialog.findViewById(R.id.score);
                            Answer[] questionBank = new Answer[dataList.size()];
                            progressBar = dialog.findViewById(R.id.progress_bar);

                            for(int i = 0; i<dataList.size(); i++){
                                List<String> answers = EnglishWordGenerator.generateRandomVietnameseWords(3,dataList.get(i).getDefine());
                                answers.add(dataList.get(i).getTerminology());
                                Collections.shuffle(answers);
                                questionBank[i] = new Answer(answers.get(0), answers.get(1), answers.get(2), answers.get(3), dataList.get(i).getTerminology(),dataList.get(i).getDefine());
                            }

                            CurrentQuestion = questionBank[currentIndex].getQuestion();
                            System.out.println(CurrentQuestion);
                            question.setText(CurrentQuestion);
                            CurrentOptionA = questionBank[currentIndex].getOptionA();
                            answer1.setText(CurrentOptionA);
                            CurrentOptionB = questionBank[currentIndex].getOptionB();
                            answer2.setText(CurrentOptionB);
                            CurrentOptionC = questionBank[currentIndex].getOptionC();
                            answer3.setText(CurrentOptionC);
                            CurrentOptionD = questionBank[currentIndex].getOptionD();
                            answer4.setText(CurrentOptionD);

                            answer1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    checkAnswer(CurrentOptionA,questionBank);
                                    updateQuestion(questionBank,dialog,dialoga);

                                }
                            });
                            answer2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    checkAnswer(CurrentOptionB,questionBank);
                                    updateQuestion(questionBank,dialog,dialoga);

                                }
                            });
                            answer3.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    checkAnswer(CurrentOptionC,questionBank);
                                    updateQuestion(questionBank,dialog,dialoga);

                                }
                            });
                            answer4.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    checkAnswer(CurrentOptionD,questionBank);
                                    updateQuestion(questionBank,dialog,dialoga);

                                }
                            });

                            dialog.show();
                            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                            dialog.getWindow().setGravity(Gravity.BOTTOM);
                        }
                    }
                });
                dialoga.show();
                dialoga.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                dialoga.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialoga.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                dialoga.getWindow().setGravity(Gravity.BOTTOM);


            }

        });
        remember_card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Dialog dialogAddTopic = new Dialog(CardActivity.this);
                dialogAddTopic.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialogAddTopic.setContentView(R.layout.add_topic);
                TextView done = dialogAddTopic.findViewById(R.id.done);
                toolbar = dialogAddTopic.findViewById(R.id.toolbar);
                toolbar.setTitle("");
                setSupportActionBar(toolbar);
                spinner = dialogAddTopic.findViewById(R.id.spinnerOptions);
                String[] spinnerOptions = {"Chỉ mình tôi", "Mọi người"};
                ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(CardActivity.this, android.R.layout.simple_spinner_item, spinnerOptions);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinner.setAdapter(spinnerAdapter);
                EditText tittle = dialogAddTopic.findViewById(R.id.topic_tittle);
                tittle.setText(course.getTittle());
                EditText decription = dialogAddTopic.findViewById(R.id.topic_description);
                decription.setText(course.getDescription());

                recyclerView3 = dialogAddTopic.findViewById(R.id.recyclerView);
                recyclerView3.setLayoutManager(new LinearLayoutManager(CardActivity.this));

                addVocabularyAdapter = new AddVocabularyAdapter(dataList);
                recyclerView3.setAdapter(addVocabularyAdapter);
                adapter.notifyDataSetChanged();
                registerForContextMenu(recyclerView3);
                addVocabularyAdapter.setOnItemLongClickListener(new AddVocabularyAdapter.OnItemLongClickListener() {
                    @Override
                    public void onItemLongClick(View view, int position) {
                        addVocabularyAdapter.setSelectedPosition(position);
                        addVocabularyAdapter.clearSelectedPosition();
                        recyclerView3.setOnCreateContextMenuListener(new View.OnCreateContextMenuListener() {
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
                            AlertDialog.Builder builder = new AlertDialog.Builder(CardActivity.this);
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
                            course = new CourseEntity();
                            course.setTittle(chude);

                            Date currentDate = new Date();
                            course.setCreated(currentDate);
                            course.setDescription(String.valueOf(decription.getText()));
                            course.setCards(dataList);
                            String selectedOption = spinner.getSelectedItem().toString();
                            appDatabase = Room.databaseBuilder(CardActivity.this, AppDatabase.class, "app_database").build();
                            CourseDao courseDao = appDatabase.courseDao();
                            if (selectedOption.equals("Chỉ mình tôi")) {

                                CourseRepository.UpdateCourseAsyncTask task = new CourseRepository.UpdateCourseAsyncTask(courseDao);
                                task.execute(course);
                                dialogAddTopic.dismiss();
                            } else if (selectedOption.equals("Mọi người")) {
                                CourseRepository.UpdateCourseAsyncTask task = new CourseRepository.UpdateCourseAsyncTask(courseDao);
                                task.execute(course);
                                ///////////////////////////////////////////////////////////
                                ///////////////////////////////////////////////////////////
                                ///////////////////////////////////////////////////////////
                                dialogAddTopic.dismiss();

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

    }
    private  void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }

    @Override
    protected void onDestroy() {
        if (vocabularyAdapter.getTextToSpeech() != null) {
            vocabularyAdapter.getTextToSpeech().stop();
            vocabularyAdapter.getTextToSpeech().shutdown();
        }
        super.onDestroy();
    }
    private void checkAnswer(String userSelection, Answer[] questionBank) {

        String correctanswer = questionBank[currentIndex].getAnswer();

        chechkout1.setText(userSelection);
        checkout2.setText(correctanswer);

        String m= chechkout1.getText().toString().trim();
        String n=checkout2.getText().toString().trim();

        if(m.equals(n))
        {
            SoundManager.playCorrectAnswerSound(CardActivity.this);
            Toast.makeText(getApplicationContext(),"Câu trả lời đúng",Toast.LENGTH_SHORT).show();
            mscore=mscore+1;
        }
        else
        {
            SoundManager.playWrongAnswerSound(CardActivity.this);
            Toast.makeText(getApplicationContext(),"Câu trả lời sai",Toast.LENGTH_SHORT).show();
        }




    }

    @SuppressLint("SetTextI18n")
    private void updateQuestion(Answer[] questionBank, Dialog dialoga, Dialog dialogb) {

        currentIndex = (currentIndex+1)%questionBank.length;

        if(currentIndex==0)
        {

            AlertDialog.Builder alert=new AlertDialog.Builder(this);
            alert.setTitle("Chúc mừng bạn đã hoàn thành bài kiểm tra");
            alert.setCancelable(false);
            alert.setMessage("Bạn được " + mscore +" điểm");
            alert.setPositiveButton("Tiếp tục", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                    dialoga.dismiss();
                    dialogb.dismiss();
                }
            });

            alert.setNegativeButton("Học lại", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    mscore=0;
                    qn=1;
                    progressBar.setProgress(0);
                    score.setText("Điểm " + mscore +"/" +questionBank.length);
                    questionNumber.setText(qn + "/" + questionBank.length +" Câu hỏi");
                }
            });

            alert.show();

        }



        CurrentQuestion=questionBank[currentIndex].getQuestion();
        question.setText(CurrentQuestion);
        CurrentOptionA=questionBank[currentIndex].getOptionA();
        answer1.setText(CurrentOptionA);
        CurrentOptionB=questionBank[currentIndex].getOptionB();
        answer2.setText(CurrentOptionB);
        CurrentOptionC=questionBank[currentIndex].getOptionC();
        answer3.setText(CurrentOptionC);
        CurrentOptionD=questionBank[currentIndex].getOptionD();
        answer4.setText(CurrentOptionD);

        qn=qn+1;

        if(qn<=questionBank.length)

        {
            questionNumber.setText(qn + "/" + questionBank.length +" Câu hỏi");
        }
        score.setText("Điểm " + mscore +"/" +questionBank.length);
        progressBar.incrementProgressBy(PROGRESS_BAR);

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
                    Toast.makeText(CardActivity.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                }
            }
        });


        alertDialog = builder.create();
        alertDialog.show();
    }

}