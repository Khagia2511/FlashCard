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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.ViewHolder>{


    private List<CourseEntity> courseEntities;
    private CourseAdapter.OnItemClickListener clickListener;
    private CourseAdapter.OnItemLongClickListener  longClickListener;
    private static Context context;
    private int selectedPosition = -1;
    public CourseAdapter(List<CourseEntity> dataList, Context context) {
        this.courseEntities = dataList;
        this.context = context;
    }
    public void setOnItemLongClickListener(CourseAdapter. OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }
    public void setOnItemClickListener(CourseAdapter.OnItemClickListener listener) {
        this.clickListener = listener;
    }
    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
    }
    @NonNull
    @Override
    public CourseAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.course, parent, false);
        return new CourseAdapter.ViewHolder(itemView, CourseAdapter.this);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseAdapter.ViewHolder holder, int position) {
        CourseEntity courseEntity = courseEntities.get(position);
        holder.bind(courseEntity);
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
    public void clearSelectedPosition() {
        int previousSelectedPosition = selectedPosition;
        selectedPosition = -1;
        if (previousSelectedPosition != -1) {
            notifyItemChanged(previousSelectedPosition);
        }
    }

    @Override
    public int getItemCount() {
        if(courseEntities == null){
            return 0;
        }
        return courseEntities.size();
    }
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView textView,textView2, textView3, textView4;
        ImageView imageView;
        private CourseAdapter adapter;
        public ViewHolder(View itemView, CourseAdapter adapter) {
            super(itemView);
            this.adapter = adapter;
            textView2 = itemView.findViewById(R.id.size);
            textView = itemView.findViewById(R.id.tittle);
            textView3 = itemView.findViewById(R.id.username);
            imageView = itemView.findViewById(R.id.profile_avatar);
            textView4 = itemView.findViewById(R.id.time);

        }
        public void bind(CourseEntity item) {
            textView.setText(item.getTittle());
            textView2.setText(String.valueOf(item.getCards().size())+" học phần");
            textView3.setText(item.getUsername());
            Glide.with(context)
                    .load(Uri.parse(item.getUser_image()))
                    .apply(RequestOptions.circleCropTransform())
                    .into(imageView);
            textView4.setText(formatDate(item.getCreated()));
        }
    }
    public static String formatDate(Date date) {
        if (date == null) {
            return "";
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(date);
    }
    public interface OnItemClickListener {
        void onItemClick(View view, int position);
    }
    public interface OnItemLongClickListener {
        void onItemLongClick(View view, int position);
    }
}
