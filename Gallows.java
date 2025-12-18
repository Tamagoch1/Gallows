import org.jetbrains.annotations.NotNull;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

class Word {
    private String word;
    private List<Character> guessedLetters;

    public Word(String word) {
        this.word = word;
        this.guessedLetters = new ArrayList<>();
    }

//    static class WordDictionary {
//        private List<String> words;
//
//        public WordDictionary(String filename) {
//            // загрузка слов из файла
//        }
//
//        public String getRandomWord() {
//            // возвращает случайное слово
//            return " ";
//        }
//    }
//
//    class GameStatistics {
//        private Map<String, PlayersStats> stats;
//
//        public void saveResult(String player, boolean won, String word) {
//            // создание статистики
//        }
//    }

    public boolean guessLetter(char letter) {
        if (guessedLetters.contains(letter)) {
//            guessLetter.add(letter);
//            return word.contains(String.valueOf(letter));
            return true;
        } else {
            guessedLetters.add(letter);
            return word.contains(String.valueOf(letter));
        }
    }

    public String getCurrentProgress() {
        StringBuilder progress = new StringBuilder();
        for (char c : word.toCharArray()) {
            if (guessedLetters.contains(c)) {
                progress.append(c).append(" ");
            } else {
                progress.append("_ ");
            }
        }
        return progress.toString().trim();
    }

    public String getWord() {
        return word;
    }

    public boolean isGuessed() {
        for (char c : word.toCharArray()) {
            if (!guessedLetters.contains(c)) {
                return false;
            }
        }
        return true;
    }
}

class Player {
    private String name;
    private int mistakes;

    public Player(String name) {
        this.name = name;
        this.mistakes = 0;
    }

    public void addMistakes() {
        mistakes++;
    }

    public int getMistakes() {
        return mistakes;
    }

    public String getName() {
        return name;
    }

    public void drawGallows(int mistakes) {
        String[] stages = {":-D", ":-|", ":-Q", "(~.~)", ":-P", ">=D", "(~.~)"};
        System.out.println(stages[Math.min(mistakes, stages.length-1)]);
    }

    public int getDrawGallows() {
        return mistakes;
    }
}

class Game {
    private static final long TIME_LIMIT = 5000;
    private Word word;
    private Player player;
//    private long lastGuessTime;

    public Game(String wordToGuess, @NotNull Player player) {
        this.word = new Word(wordToGuess);
        this.player = player;
//        this.lastGuessTime = System.currentTimeMillis();
        log("Начата новая игра для игрока: " + player.getName() + " со словом: " + wordToGuess);
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);
        long lastMistakeTime = 0;

        while (player.getMistakes() < 6 && !word.isGuessed()) {
            System.out.println("Current word: " + word.getCurrentProgress());
            System.out.print("Guess the letter: ");
            String input = scanner.nextLine();
            char letter;

            if (input.length() != 1 || !Character.isLetter(input.charAt(0))) {
                System.out.println("Please, enter a one letter.");
                continue;
            }

            long currentTime = System.currentTimeMillis();
            if (currentTime - lastMistakeTime < TIME_LIMIT) {
                System.out.println("Error: please, wait 5s before new mistake.");
                continue;
            }

            lastMistakeTime = currentTime;
            player.addMistakes();

            letter = Character.toLowerCase(input.charAt(0));
            log("Игрок " + player.getName() + " попытался угадать букву: " + letter);

            System.out.println("Player " + player.getName() + " tried to guess letter: " + letter);

            if (!word.guessLetter(letter)) {
                player.addMistakes();
                System.out.println("Wrong! You have " + (6 - player.getMistakes()) + " mistakes " + player.getDrawGallows());
                log("Неправильная попытка: " + letter + ". Количество ошибок: " + player.getMistakes());
            }
        }

        if (word.isGuessed()) {
            System.out.println("Congratulation, " + player.getName() + "! You guessed word: " + word.getCurrentProgress());
            log("Игрок " + player.getName() + " угадал слово: " + word.getWord());
        } else {
            System.out.println("You loose! Guessed word been: " + word.getWord());
            log("Игрок " + player.getName() + " проиграл. Загаданное слово: " + word.getWord());
        }
    }

//    @Contract(pure = true)
//    private static boolean isValidLetter(@NotNull String input) {
//        return input.matches("[a-zA-Z]");
//    }

    private void log(String message) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("log.txt", true))) {
            Instant LocaleDateTime = null;
            writer.write(Instant.now() + " - " + message);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error writing in journal: " + message);
        }
    }
}

public class Gallows {

    public static final String[] WORDS = {
            "Автовокзал", "Выносливый", "Разноречие", "Подлокотник", "Скворечник", "Комбинация", "Клавиатура",
            "Инкассатор", "Абстракция", "Программист", "Джава", "Бездельный", "Аппаратчик", "Дислокация",
            "Запорошить", "Книгообмен", "Окружность", "Счастливец", "Угораздить", "Хиромантия", "Химический",
            "Хризантема", "Хвастливый", "Чертовщина", "Юмористика", "Бессмертие", "Воссоздать", "Безотцовщина",
            "Балетмейстер", "Безрассудный", "Благозвучный", "Вещественный", "Группировать", "Гидротехника",
            "Единственный", "Жертвователь", "Коммуникация", "Мудрствовать", "Товарищество", "Финишировать"
    };

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        Random random = new Random();
        boolean playAgain = true;

        System.out.print("Enter your name: ");
        String playerName = scanner.nextLine();

        while (playAgain) {
            System.out.println("Welcome to the game 'Gallows' " + playerName + "!");
            System.out.println("Do you want start new game? (y/n): ");
            String response = scanner.nextLine();

            if (response.equalsIgnoreCase("y")) {
                String wordToGuess = WORDS[random.nextInt(WORDS.length)];
                Game game = new Game(wordToGuess, new Player(playerName));
//                System.out.println("Guessed word: " + wordToGuess); // отладка
                game.start();
            } else {
                playAgain = false;
                System.out.println("Thank you for the game! Good luck!");
            }
        }
        scanner.close();
    }
}
