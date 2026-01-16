package com.example.flashcard.adapters;

import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.flashcard.R;
import com.example.flashcard.entinies.CourseEntity;
import com.example.flashcard.entinies.FolderEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FolderAdapter extends RecyclerView.Adapter<FolderAdapter.ViewHolder>{
    private List<FolderEntity> folderEntities;
    private FolderAdapter.OnItemClickListener clickListener;
    private FolderAdapter.OnItemLongClickListener longClickListener;
    private static Context context;
    private int selectedPosition = -1;
    public FolderAdapter(List<FolderEntity> dataList, Context context) {
        this.folderEntities = dataList;
        this.context = context;
    }
    public void setOnItemLongClickListener(FolderAdapter.OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }
    public void setOnItemClickListener(FolderAdapter.OnItemClickListener listener) {
        this.clickListener = listener;
    }
    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
    }
    @NonNull
    @Override
    public FolderAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.folder, parent, false);
        return new FolderAdapter.ViewHolder(itemView, FolderAdapter.this);
    }

    @Override
    public void onBindViewHolder(@NonNull FolderAdapter.ViewHolder holder, int position) {
        FolderEntity folderEntity = folderEntities.get(position);
        holder.bind(folderEntity);
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                int adapterPosition = holder.getAdapterPosition();
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    if (longClickListener != null) {
                        setSelectedPosition(adapterPosition);
                        longClickListener.onItemLongClick(view, adapterPosition);
                    }
                    return true;
                }
                return false;
            }
        });
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int adapterPosition = holder.getAdapterPosition();
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    if (clickListener != null) {
                        setSelectedPosition(adapterPosition);
                        clickListener.onItemClick(v, adapterPosition);
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return folderEntities.size();
    }
    public void clearSelectedPosition() {
        int previousSelectedPosition = selectedPosition;
        selectedPosition = -1;
        if (previousSelectedPosition != -1) {
            notifyItemChanged(previousSelectedPosition);
        }
    }
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView textView,textView2, textView3;
        ImageView imageView;
        private FolderAdapter adapter;
        public ViewHolder(View itemView, FolderAdapter adapter) {
            super(itemView);
            this.adapter = adapter;
            textView2 = itemView.findViewById(R.id.size);
            textView = itemView.findViewById(R.id.tittle);
            textView3 = itemView.findViewById(R.id.username);
            imageView = itemView.findViewById(R.id.profile_avatar);


        }
        public void bind(FolderEntity item) {
            textView.setText(item.getName());
            if(item.getCourseEntityLíst()==null){
                textView2.setText("0 học phần");
            }
            else{
                textView2.setText(String.valueOf(item.getCourseEntityLíst().size())+" học phần");
            }
            textView3.setText(item.getUser_name());
            Glide.with(context)
                    .load(Uri.parse(item.getUser_image()))
                    .apply(RequestOptions.circleCropTransform())
                    .into(imageView);

        }
    }

    public interface OnItemClickListener {
        void onItemClick(View view, int position);

    }
    public interface OnItemLongClickListener {
        void onItemLongClick(View view, int position);
    }
}
