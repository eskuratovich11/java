package hangman;

import java.util.HashSet;
import java.util.Set;

public class Game {
    private final String word;
    private final Set<Character> guessedLetters;
    private final Set<Character> incorrectLetters;
    private int attemptsLeft;
    private GameState state;

    public Game(String word) {
        this.word = word.toLowerCase();
        this.guessedLetters = new HashSet<>();
        this.incorrectLetters = new HashSet<>();
        this.attemptsLeft = 6;
        this.state = GameState.IN_PROGRESS;
    }

    public boolean guessLetter(char letter) {
        if (state != GameState.IN_PROGRESS) {
            return false;
        }

        char lowerLetter = Character.toLowerCase(letter);

        if (guessedLetters.contains(lowerLetter) || incorrectLetters.contains(lowerLetter)) {
            throw new IllegalArgumentException("Эта буква уже была использована");
        }

        if (word.contains(String.valueOf(lowerLetter))) {
            guessedLetters.add(lowerLetter);
            checkWinCondition();
            return true;
        } else {
            incorrectLetters.add(lowerLetter);
            attemptsLeft--;
            checkLoseCondition();
            return false;
        }
    }

    private void checkWinCondition() {
        for (char c : word.toCharArray()) {
            if (!guessedLetters.contains(c)) {
                return;
            }
        }
        state = GameState.WON;
    }

    private void checkLoseCondition() {
        if (attemptsLeft <= 0) {
            state = GameState.LOST;
        }
    }

    public String getMaskedWord() {
        StringBuilder masked = new StringBuilder();
        for (char c : word.toCharArray()) {
            if (guessedLetters.contains(c) || !Character.isLetter(c)) {
                masked.append(c).append(" ");
            } else {
                masked.append("_ ");
            }
        }
        return masked.toString().trim();
    }

    public String getWord() { return word; }
    public int getAttemptsLeft() { return attemptsLeft; }
    public Set<Character> getIncorrectLetters() { return new HashSet<>(incorrectLetters); }
    public GameState getState() { return state; }
}