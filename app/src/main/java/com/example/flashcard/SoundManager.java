package com.example.flashcard;

import android.content.Context;
import android.media.MediaPlayer;

public class SoundManager {
    private static MediaPlayer mediaPlayer;

    public static void playCorrectAnswerSound(Context context) {
        // Release previous MediaPlayer to avoid overlapping sounds
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }

        // Create a new MediaPlayer to play the correct answer sound
        mediaPlayer = MediaPlayer.create(context, R.raw.correct);

        // Start playing the sound
        mediaPlayer.start();

        // Set an event listener to release the MediaPlayer when the sound is complete
        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                mp.release();
            }
        });
    }
    public static void playWrongAnswerSound(Context context) {

        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(context, R.raw.correct);
        mediaPlayer.start();
        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                mp.release();
            }
        });
    }
}
