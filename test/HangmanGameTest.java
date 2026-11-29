import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import org.junit.Test;

public class HangmanGameTest {

    @Test
    public void newGameHidesEveryLetter() {
        HangmanGame g = new HangmanGame("Kitchen");
        assertEquals("_ _ _ _ _ _ _ ", g.maskedWord());
        assertEquals(HangmanGame.MAX_GUESSES, g.remainingGuesses());
        assertFalse(g.isWon());
        assertFalse(g.isLost());
    }

    @Test
    public void correctGuessRevealsEveryMatchAndIsCaseInsensitive() {
        HangmanGame g = new HangmanGame("balloon");
        assertEquals(HangmanGame.Result.CORRECT, g.guess('L'));
        assertEquals("_ _ l l _ _ _ ", g.maskedWord());
        assertEquals(HangmanGame.MAX_GUESSES, g.remainingGuesses());
    }

    @Test
    public void wrongGuessCostsOneLifeAndIsListed() {
        HangmanGame g = new HangmanGame("balloon");
        assertEquals(HangmanGame.Result.WRONG, g.guess('z'));
        assertEquals(HangmanGame.Result.WRONG, g.guess('q'));
        assertEquals(HangmanGame.MAX_GUESSES - 2, g.remainingGuesses());
        assertEquals("z q", g.incorrectGuesses());
    }

    @Test
    public void repeatedOrNonLetterGuessesAreFree() {
        HangmanGame g = new HangmanGame("balloon");
        g.guess('z');
        assertEquals(HangmanGame.Result.ALREADY_GUESSED, g.guess('Z'));
        assertEquals(HangmanGame.Result.NOT_A_LETTER, g.guess('7'));
        assertEquals(HangmanGame.MAX_GUESSES - 1, g.remainingGuesses());
    }

    @Test
    public void guessingEveryLetterWins() {
        HangmanGame g = new HangmanGame("balloon");
        for (char c : "balon".toCharArray()) {
            g.guess(c);
        }
        assertTrue(g.isWon());
        assertEquals("b a l l o o n ", g.maskedWord());
    }

    @Test
    public void sevenWrongGuessesLose() {
        HangmanGame g = new HangmanGame("balloon");
        for (char c : "qwertyu".toCharArray()) {
            g.guess(c);
        }
        assertTrue(g.isLost());
        assertFalse(g.isWon());
    }

    @Test
    public void onlyWordsOfSevenToTenLettersAreLoaded() {
        List<String> words = HangmanGame.loadWords(new Scanner("short Kitchens exactly7 supercalifragilistic tenletters"));
        assertEquals(Arrays.asList("kitchens", "exactly7", "tenletters"), words);
    }

    @Test
    public void pickWordIsRepeatableWithASeed() {
        List<String> words = Arrays.asList("kitchens", "balloons", "tenletters");
        assertEquals(HangmanGame.pickWord(words, new Random(42)), HangmanGame.pickWord(words, new Random(42)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyWordListIsRejected() {
        HangmanGame.pickWord(Arrays.<String>asList(), new Random());
    }
}
