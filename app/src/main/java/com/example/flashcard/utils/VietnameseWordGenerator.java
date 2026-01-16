package com.example.flashcard.utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class VietnameseWordGenerator {
    private static final List<String> VIETNAMESE_WORDS = new ArrayList<>();
    private static final Set<String> chosenWords = new HashSet<>();
    static {
        VIETNAMESE_WORDS.add("điện thoại");
        VIETNAMESE_WORDS.add("bàn làm việc");
        VIETNAMESE_WORDS.add("trường học");
        VIETNAMESE_WORDS.add("bênh viện");
        VIETNAMESE_WORDS.add("con chó");
        VIETNAMESE_WORDS.add("con mèo");
        VIETNAMESE_WORDS.add("siêu thị");
        VIETNAMESE_WORDS.add("cái bàn");
        VIETNAMESE_WORDS.add("viên kẹo");
        VIETNAMESE_WORDS.add("thầy giáo");
        VIETNAMESE_WORDS.add("xin lỗi");
        VIETNAMESE_WORDS.add("nhà lầu");
        VIETNAMESE_WORDS.add("siêu xe");
        VIETNAMESE_WORDS.add("con hươu");

    }

    public static String generateRandomVietnameseWord(String word) {
        Random random = new Random();

        // Chọn một từ ngẫu nhiên từ danh sách
        String randomWord = VIETNAMESE_WORDS.get(random.nextInt(VIETNAMESE_WORDS.size()));

        // Kiểm tra xem từ đã được chọn trước đó hoặc trùng với từ word chưa
        while (chosenWords.contains(randomWord) || randomWord.equals(word)) {
            randomWord = VIETNAMESE_WORDS.get(random.nextInt(VIETNAMESE_WORDS.size()));
        }

        // Thêm từ vào danh sách đã chọn
        chosenWords.add(randomWord);

        return randomWord;
    }


    public static List<String> generateRandomVietnameseWords(int numberOfWords, String word) {
        List<String> randomWords = new ArrayList<>();
        for (int i = 0; i < numberOfWords; i++) {
            randomWords.add(generateRandomVietnameseWord(word));
        }
        // Xóa danh sách các từ đã chọn để sử dụng lại
        chosenWords.clear();
        return randomWords;
    }
}
