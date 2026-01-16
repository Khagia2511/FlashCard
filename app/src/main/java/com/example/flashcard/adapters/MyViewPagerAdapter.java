package com.example.flashcard.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.flashcard.fragments.ClassFragment;
import com.example.flashcard.fragments.CourseFragment;
import com.example.flashcard.fragments.FolderFragment;


public class MyViewPagerAdapter extends FragmentStateAdapter {
    public MyViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position){
            case 0:
                return new CourseFragment();
            case 1:
                return new ClassFragment();
            case 2:
                return new FolderFragment();
            default:
                return new CourseFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}