# Hangman (Java Swing)

[![tests](https://github.com/Tomi419/Extended-Javas/actions/workflows/tests.yml/badge.svg)](https://github.com/Tomi419/Extended-Javas/actions/workflows/tests.yml)

A desktop Hangman game written in Java with Swing:

- Each round picks a random 7–10 letter word from a 15,000-word list (`wordlist.txt`).
- You get seven wrong guesses and 60 seconds to solve the word.
- Repeated letters and non-letters don't cost a guess.

## Structure

| File | Role |
| --- | --- |
| `src/HangmanGame.java` | The rules of one round: guessing, the masked word, win/lose, and loading and picking words. It has no UI code, so it can be unit-tested. |
| `src/Main.java` | Swing window and a `javax.swing.Timer` countdown that drives a `HangmanGame` |
| `test/HangmanGameTest.java` | JUnit 4 tests for the game rules |

## Run the game

Run this from the repository root, because the word list is loaded from there:

```bash
javac -d out src/*.java
java -cp out Main
```

## Run the tests

The tests run in GitHub Actions on every push and pull request. To run them locally:

```bash
mkdir -p lib
curl -sSfL -o lib/junit-4.13.2.jar https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar
curl -sSfL -o lib/hamcrest-core-1.3.jar https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar
javac -d out -cp "lib/*" src/*.java test/*.java
java -cp "out:lib/*" org.junit.runner.JUnitCore HangmanGameTest
```
