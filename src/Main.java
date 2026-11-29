import java.awt.Font;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Random;
import javax.swing.*;

/** Swing front end: one letter per guess, seven wrong guesses and 60 seconds per word. */
public class Main {
    private static final String WORDLIST_FILENAME = "wordlist.txt";
    private static final int SECONDS_PER_WORD = 60;

    private static final Random random = new Random();
    private static List<String> words;
    private static HangmanGame game;
    private static int timeLeft;
    private static Timer timer;

    private static JFrame frame;
    private static JLabel wordLabel;
    private static JLabel remainingLabel;
    private static JLabel incorrectGuessesLabel;
    private static JLabel timerLabel;
    private static JTextField inputField;

    public static void main(String[] args) throws FileNotFoundException {
        words = HangmanGame.loadWords(new File(WORDLIST_FILENAME));
        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
            newGame();
        });
    }

    private static JLabel label(String text, int size) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.PLAIN, size));
        return l;
    }

    private static JPanel row(JComponent... parts) {
        JPanel p = new JPanel();
        for (JComponent c : parts) {
            p.add(c);
        }
        return p;
    }

    private static void createAndShowGUI() {
        frame = new JFrame("Hangman Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        wordLabel = label("", 24);
        remainingLabel = label("", 18);
        incorrectGuessesLabel = label("", 18);
        timerLabel = label("", 18);
        inputField = new JTextField(1);
        inputField.addActionListener(e -> processInput());
        JButton submitButton = new JButton("Submit");
        submitButton.addActionListener(e -> processInput());

        JPanel inputPanel = row(new JLabel("Guess a letter: "), inputField, submitButton);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel content = (JPanel) frame.getContentPane();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        for (JPanel p : new JPanel[] {row(wordLabel), row(remainingLabel), row(incorrectGuessesLabel), row(timerLabel), inputPanel}) {
            content.add(p);
            content.add(Box.createVerticalStrut(10));
        }

        // javax.swing.Timer fires on the event thread, so it can update labels safely.
        timer = new Timer(1000, e -> tick());
        frame.pack();
        frame.setVisible(true);
    }

    private static void newGame() {
        game = new HangmanGame(HangmanGame.pickWord(words, random));
        timeLeft = SECONDS_PER_WORD;
        refresh();
        timer.restart();
        inputField.requestFocusInWindow();
    }

    private static void refresh() {
        wordLabel.setText(game.maskedWord());
        remainingLabel.setText("Guesses remaining: " + game.remainingGuesses());
        incorrectGuessesLabel.setText("Incorrect guesses: " + game.incorrectGuesses());
        timerLabel.setText("Time left: " + timeLeft + "s");
        frame.pack();
    }

    private static void tick() {
        timeLeft--;
        timerLabel.setText("Time left: " + timeLeft + "s");
        if (timeLeft <= 0) {
            endGame("Time's up! You lose. The word was " + game.word() + ".");
        }
    }

    private static void endGame(String message) {
        timer.stop();
        JOptionPane.showMessageDialog(frame, message);
        newGame();
    }

    private static void processInput() {
        String text = inputField.getText().trim();
        inputField.setText("");
        if (text.length() != 1) {
            return;
        }
        switch (game.guess(text.charAt(0))) {
            case NOT_A_LETTER:
                JOptionPane.showMessageDialog(frame, "Please enter a letter.");
                return;
            case ALREADY_GUESSED:
                JOptionPane.showMessageDialog(frame, "You already guessed this letter.");
                return;
            default:
                refresh();
        }
        if (game.isWon()) {
            endGame("You win!");
        } else if (game.isLost()) {
            endGame("You lose. The word was " + game.word() + ".");
        }
    }
}
