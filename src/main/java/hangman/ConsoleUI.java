package hangman;

import java.util.Scanner;
import java.util.Set;

public class ConsoleUI {
    private final Scanner scanner;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    public void printWelcome() {
        System.out.println("=== Игра 'Виселица' ===");
        System.out.println("Введите 'help' для просмотра команд");
    }

    public void printHelp() {
        System.out.println("\n=== Помощь ===");
        System.out.println("start - начать новую игру");
        System.out.println("guess <буква> - угадать букву");
        System.out.println("help - показать эту справку");
        System.out.println("quit - выйти из игры");
        System.out.println("\nПравила:");
        System.out.println("- Угадайте слово по буквам");
        System.out.println("- У вас есть 6 попыток");
        System.out.println("- Используйте только буквы кириллицы или латиницы");
    }

    public void printGameState(Game game) {
        System.out.println("\nСлово: " + game.getMaskedWord());
        System.out.println("Осталось попыток: " + game.getAttemptsLeft());

        Set<Character> incorrect = game.getIncorrectLetters();
        if (!incorrect.isEmpty()) {
            System.out.println("Неверные буквы: " + incorrect);
        }
    }

    public void printWinMessage() {
        System.out.println("\nПоздравляем! Вы выиграли!");
    }

    public void printLoseMessage(String word) {
        System.out.println("\nВы проиграли. Загаданное слово: " + word);
    }

    public void printQuitMessage(String word) {
        System.out.println("\nИгра окончена. Загаданное слово: " + word);
    }

    public String getInput() {
        System.out.print("\n> ");
        return scanner.nextLine().trim();
    }

    public void printError(String message) {
        System.out.println("Ошибка: " + message);
    }

    public void printMessage(String message) {
        System.out.println(message);
    }

    public void close() {
        scanner.close();
    }
}