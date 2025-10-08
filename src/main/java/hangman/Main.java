package hangman;

public class Main {
    private final ConsoleUI ui;
    private final WordProvider wordProvider;
    private Game currentGame;

    public Main() {
        this.ui = new ConsoleUI();
        this.wordProvider = new WordProvider();
    }

    public void run() {
        ui.printWelcome();

        while (true) {
            String input = ui.getInput();

            if (input.equalsIgnoreCase("quit")) {
                handleQuit();
                break;
            } else if (input.equalsIgnoreCase("help")) {
                ui.printHelp();
            } else if (input.equalsIgnoreCase("start")) {
                startNewGame();
            } else if (input.toLowerCase().startsWith("guess ")) {
                handleGuess(input);
            } else {
                ui.printError("Неизвестная команда. Введите 'help' для справки.");
            }

            checkGameState();
        }

        ui.close();
    }

    private void startNewGame() {
        String word = wordProvider.getRandomWord();
        currentGame = new Game(word);
        ui.printMessage("Новая игра начата!");
        ui.printGameState(currentGame);
    }

    private void handleGuess(String input) {
        if (currentGame == null || currentGame.getState() != GameState.IN_PROGRESS) {
            ui.printError("Сначала начните игру командой 'start'");
            return;
        }

        if (input.length() != 7) {
            ui.printError("Пожалуйста, введите одну букву");
            return;
        }

        char letter = input.charAt(6);

        if (!isValidLetter(letter)) {
            ui.printError("Недопустимый символ. Используйте только буквы кириллицы или латиницы");
            return;
        }

        try {
            boolean correct = currentGame.guessLetter(letter);
            if (correct) {
                ui.printMessage("Верно!");
            } else {
                ui.printMessage("Неверно!");
            }
            ui.printGameState(currentGame);
        } catch (IllegalArgumentException e) {
            ui.printError(e.getMessage());
        }
    }

    private boolean isValidLetter(char c) {
        return Character.isLetter(c) &&
                (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CYRILLIC ||
                        Character.UnicodeBlock.of(c) == Character.UnicodeBlock.BASIC_LATIN);
    }

    private void checkGameState() {
        if (currentGame != null) {
            switch (currentGame.getState()) {
                case WON:
                    ui.printWinMessage();
                    currentGame = null;
                    break;
                case LOST:
                    ui.printLoseMessage(currentGame.getWord());
                    currentGame = null;
                    break;
            }
        }
    }

    private void handleQuit() {
        if (currentGame != null && currentGame.getState() == GameState.IN_PROGRESS) {
            ui.printQuitMessage(currentGame.getWord());
        } else {
            ui.printMessage("Игра окончена.");
        }
    }

    public static void main(String[] args) {
        new Main().run();
    }
}