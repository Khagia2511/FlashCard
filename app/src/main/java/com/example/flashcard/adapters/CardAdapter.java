package com.example.flashcard.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcard.R;
import com.example.flashcard.entinies.VocabularyEntity;
import com.wajahatkarim3.easyflipview.EasyFlipView;

import java.util.List;

public class CardAdapter extends RecyclerView.Adapter<CardAdapter.ViewHolder>{
    private List<VocabularyEntity> vocabularyEntities;
    public CardAdapter(List<VocabularyEntity> dataList) {
        this.vocabularyEntities = dataList;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.card, parent, false);
        return new CardAdapter.ViewHolder(itemView, CardAdapter.this);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VocabularyEntity vocabulary = vocabularyEntities.get(position);
        holder.bind(vocabulary);


    }

    @Override
    public int getItemCount() {
        return vocabularyEntities.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView font, back;
        private CardAdapter adapter;
        private final EasyFlipView flipView;
        public ViewHolder(View itemView, CardAdapter adapter) {
            super(itemView);
            this.adapter = adapter;
            font = itemView.findViewById(R.id.thuat_ngu);
            back = itemView.findViewById(R.id.dinh_nghia);
            flipView = itemView.findViewById(R.id.flipView);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    flipView.flipTheView();
                }
            });

        }
        public void bind(VocabularyEntity item) {
            font.setText(item.getTerminology());
            back.setText(item.getDefine());
            System.out.println(item.getDefine()+item.getTerminology());

        }
    }

}
