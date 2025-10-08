package hangman;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WordProvider {
    private final Random random;

    public WordProvider() {
        this.random = new Random();
    }

    public String getRandomWord() {
        String word = getWordFromFile();
        if (word != null) {
            return word;
        }

        word = getWordFromApi();
        if (word != null) {
            return word;
        }
        return getBackupWord();
    }

    private String getWordFromFile() {
        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("words.txt");
            if (inputStream != null) {
                List<String> lines = new ArrayList<>();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        lines.add(line.trim());
                    }
                }

                List<String> validWords = new ArrayList<>();
                for (String word : lines) {
                    if (!word.isEmpty() && word.matches("[a-zA-Zа-яА-Я]+")) {
                        validWords.add(word.toLowerCase());
                    }
                }
                if (!validWords.isEmpty()) {
                    return validWords.get(random.nextInt(validWords.size()));
                }
            } else {
                System.out.println("Файл words.txt не найден в resources");
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
        return null;
    }

    private String getWordFromApi() {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet("https://api.datamuse.com/words?ml=game&max=100");

            try (ClassicHttpResponse response = httpClient.executeOpen(null, request, null)) {
                int statusCode = response.getCode();
                if (statusCode != 200) {
                    System.out.println("Ошибка API: статус " + statusCode);
                    return null;
                }
                String jsonResponse = EntityUtils.toString(response.getEntity());
                JSONArray wordsArray = new JSONArray(jsonResponse);
                List<String> words = new ArrayList<>();
                for (int i = 0; i < wordsArray.length(); i++) {
                    JSONObject wordObj = wordsArray.getJSONObject(i);
                    String word = wordObj.getString("word");
                    if (word.matches("[a-zA-Z]+")) {
                        words.add(word.toLowerCase());
                    }
                }
                if (!words.isEmpty()) {
                    return words.get(random.nextInt(words.size()));
                }
            }

        } catch (IOException | ParseException e) {
            System.out.println("Ошибка при получении слова из API: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неожиданная ошибка при работе с API: " + e.getMessage());
        }
        return null;
    }


    private String getBackupWord() {
        String[] backupWords = {
                "java", "kernel", "hangman"
        };
        return backupWords[random.nextInt(backupWords.length)].toLowerCase();
    }
}