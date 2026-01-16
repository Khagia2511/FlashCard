package com.example.flashcard.adapters;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcard.R;
import com.example.flashcard.activities.MainActivity;
import com.example.flashcard.entinies.VocabularyEntity;
import com.wajahatkarim3.easyflipview.EasyFlipView;

import java.util.List;
import java.util.Locale;

public class VocabularyAdapter extends RecyclerView.Adapter<VocabularyAdapter.ViewHolder> implements TextToSpeech.OnInitListener {
    private TextToSpeech textToSpeech;
    private List<VocabularyEntity> vocabularyEntities;
    public VocabularyAdapter(List<VocabularyEntity> dataList, Context context) {
        this.vocabularyEntities = dataList;
        this.textToSpeech = new TextToSpeech(context, this);
    }

    public TextToSpeech getTextToSpeech() {
        return textToSpeech;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.vocabulary, parent, false);
        return new VocabularyAdapter.ViewHolder(itemView, VocabularyAdapter.this);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VocabularyEntity vocabulary = vocabularyEntities.get(position);
        holder.bind(vocabulary);
        holder.volume.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                VocabularyEntity vocabulary = vocabularyEntities.get(holder.getAdapterPosition());
                speak(vocabulary.getTerminology()+vocabulary.getDefine());
            }
        });

    }

    @Override
    public int getItemCount() {
        return vocabularyEntities.size();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech.setLanguage(Locale.GERMAN);
        } else {
            Log.e("TTS", "Initialization failed");
        }
    }
    public void speak(String text) {
        if (textToSpeech != null) {
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    // Đừng quên giải phóng TextToSpeech khi không cần sử dụng nữa
    public void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView dinh_nghia, thuat_ngu;
        private VocabularyAdapter adapter;
        ImageView volume, mark;
        public ViewHolder(View itemView, VocabularyAdapter adapter) {
            super(itemView);
            this.adapter = adapter;
            dinh_nghia = itemView.findViewById(R.id.dinh_nghia);
            thuat_ngu = itemView.findViewById(R.id.thuat_ngu);
            volume = itemView.findViewById(R.id.volume);
            mark = itemView.findViewById(R.id.mark);



        }
        public void bind(VocabularyEntity item) {
            thuat_ngu.setText(item.getTerminology());
            dinh_nghia.setText(item.getDefine());

        }
    }



}
