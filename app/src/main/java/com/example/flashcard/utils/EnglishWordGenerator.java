package com.example.flashcard.utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class EnglishWordGenerator {
    private static final List<String> ENGLISH_WORDS = new ArrayList<>();
    private static final Set<String> chosenWords = new HashSet<>();
    static {
        ENGLISH_WORDS.add("Italic");
        ENGLISH_WORDS.add("Banana");
        ENGLISH_WORDS.add("Ubiquitous");
        ENGLISH_WORDS.add("Lethargic");
        ENGLISH_WORDS.add("Cacophony");
        ENGLISH_WORDS.add("Mellifluous");
        ENGLISH_WORDS.add("Elephant");
        ENGLISH_WORDS.add("Tiger");
        ENGLISH_WORDS.add("Voracious");
        ENGLISH_WORDS.add("Sycophant");
        ENGLISH_WORDS.add("Monkey");
        ENGLISH_WORDS.add("Obfuscate");
        ENGLISH_WORDS.add("Panacea");
        ENGLISH_WORDS.add("Tiger");
        ENGLISH_WORDS.add("Pernicious");
        ENGLISH_WORDS.add("Idyllic");
        ENGLISH_WORDS.add("King");
        ENGLISH_WORDS.add("Bird");
        ENGLISH_WORDS.add("Serendipity");
        ENGLISH_WORDS.add("Apple");



    }

    public static String generateRandomEnglishWord(String word) {
        Random random = new Random();

        // Chọn một từ ngẫu nhiên từ danh sách
        String randomWord = ENGLISH_WORDS.get(random.nextInt(ENGLISH_WORDS.size()));

        // Kiểm tra xem từ đã được chọn trước đó hoặc trùng với từ word chưa
        while (chosenWords.contains(randomWord) || randomWord.equals(word)) {
            randomWord = ENGLISH_WORDS.get(random.nextInt(ENGLISH_WORDS.size()));
        }

        // Thêm từ vào danh sách đã chọn
        chosenWords.add(randomWord);

        return randomWord;
    }

    public static List<String> generateRandomVietnameseWords(int numberOfWords, String word) {
        List<String> randomWords = new ArrayList<>();
        for (int i = 0; i < numberOfWords; i++) {
            randomWords.add(generateRandomEnglishWord(word));
        }
        // Xóa danh sách các từ đã chọn để sử dụng lại
        chosenWords.clear();
        return randomWords;
    }
}
