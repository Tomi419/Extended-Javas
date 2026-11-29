import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

/** The rules of one round of Hangman, kept separate from the Swing UI so they can be tested. */
public class HangmanGame {
    public static final int MAX_GUESSES = 7;
    public static final int MIN_WORD_LENGTH = 7;
    public static final int MAX_WORD_LENGTH = 10;

    public enum Result { CORRECT, WRONG, ALREADY_GUESSED, NOT_A_LETTER }

    private final String word;
    private final Set<Character> guessed = new LinkedHashSet<>();
    private final Set<Character> wrong = new LinkedHashSet<>();
    private int remainingGuesses = MAX_GUESSES;

    public HangmanGame(String word) {
        if (word == null || word.isEmpty()) {
            throw new IllegalArgumentException("word must not be empty");
        }
        this.word = word.toLowerCase();
    }

    public Result guess(char c) {
        if (!Character.isLetter(c)) {
            return Result.NOT_A_LETTER;
        }
        c = Character.toLowerCase(c);
        if (!guessed.add(c)) {
            return Result.ALREADY_GUESSED;
        }
        if (word.indexOf(c) >= 0) {
            return Result.CORRECT;
        }
        wrong.add(c);
        remainingGuesses--;
        return Result.WRONG;
    }

    /** The word with unguessed letters shown as underscores, e.g. "_ a _ _ ". */
    public String maskedWord() {
        StringBuilder sb = new StringBuilder();
        for (char c : word.toCharArray()) {
            sb.append(guessed.contains(c) ? c : '_').append(' ');
        }
        return sb.toString();
    }

    public String incorrectGuesses() {
        StringBuilder sb = new StringBuilder();
        for (char c : wrong) {
            sb.append(c).append(' ');
        }
        return sb.toString().trim();
    }

    public boolean isWon() {
        for (char c : word.toCharArray()) {
            if (!guessed.contains(c)) {
                return false;
            }
        }
        return true;
    }

    public boolean isLost() {
        return remainingGuesses <= 0;
    }

    public int remainingGuesses() {
        return remainingGuesses;
    }

    public String word() {
        return word;
    }

    /** Words from a whitespace-separated list whose length is within the allowed range. */
    public static List<String> loadWords(Scanner in) {
        List<String> words = new ArrayList<>();
        while (in.hasNext()) {
            String w = in.next().trim();
            if (w.length() >= MIN_WORD_LENGTH && w.length() <= MAX_WORD_LENGTH) {
                words.add(w.toLowerCase());
            }
        }
        return words;
    }

    public static List<String> loadWords(File file) throws FileNotFoundException {
        try (Scanner in = new Scanner(file)) {
            return loadWords(in);
        }
    }

    public static String pickWord(List<String> words, Random random) {
        if (words.isEmpty()) {
            throw new IllegalArgumentException("no words of the right length");
        }
        return words.get(random.nextInt(words.size()));
    }
}
