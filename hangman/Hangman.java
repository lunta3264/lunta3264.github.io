/*
 * File: Hangman.java
 * ------------------
 * This program plays the game of Hangman. The computer picks a
 * random secret word from the lexicon and the player guesses it one
 * letter at a time. The game ends when the player has guessed every
 * letter of the word or has made 8 wrong guesses. The console is
 * used for input and messages; the HangmanCanvas next to it shows
 * the scaffold, the body parts, the word and the wrong guesses.
 */

import acm.program.*;
import acm.util.*;

public class Hangman extends ConsoleProgram {

	/** Number of wrong guesses the player may make before losing. */
	private static final int MAX_GUESSES = 8;

	/** Character used to show a letter that has not been guessed yet. */
	private static final char HIDDEN_LETTER = '-';

	/** Adds the graphics canvas next to the console before run() starts. */
	public void init() {
		canvas = new HangmanCanvas();
		add(canvas);
	}

	public void run() {
		lexicon = new HangmanLexicon();
		println("Welcome to Hangman!");
		playGame();
	}

	/** Plays one complete game of Hangman. */
	private void playGame() {
		setUpGame();
		while (guessesLeft > 0 && !isWordGuessed()) {
			printStatus();
			char guess = readGuess();
			processGuess(guess);
		}
		printResult();
	}

	/** Picks a new secret word and resets the game state and the canvas. */
	private void setUpGame() {
		secretWord = pickSecretWord();
		currentWord = hideWord(secretWord);
		guessesLeft = MAX_GUESSES;
		canvas.reset();
		canvas.displayWord(currentWord);
	}

	/** Returns a random word from the lexicon, in upper case. */
	private String pickSecretWord() {
		int index = rgen.nextInt(0, lexicon.getWordCount() - 1);
		return lexicon.getWord(index).toUpperCase();
	}

	/** Returns a string with one hyphen for every letter of the word. */
	private String hideWord(String word) {
		String result = "";
		for (int i = 0; i < word.length(); i++) {
			result += HIDDEN_LETTER;
		}
		return result;
	}

	/** Shows the word so far and how many guesses the player has left. */
	private void printStatus() {
		println("The word now looks like this: " + currentWord);
		if (guessesLeft == 1) {
			println("You have only one guess left.");
		} else {
			println("You have " + guessesLeft + " guesses left.");
		}
	}

	/*
	 * Asks for a guess until the player types exactly one letter, and
	 * returns that letter in upper case, so 'a' and 'A' are the same
	 * guess. Anything else gets an error message and another try.
	 */
	private char readGuess() {
		while (true) {
			String line = readLine("Your guess: ").trim();
			if (line.length() == 1 && isEnglishLetter(line.charAt(0))) {
				return Character.toUpperCase(line.charAt(0));
			}
			println("Illegal guess. Please enter a single letter (A-Z).");
		}
	}

	/** Returns true if ch is a letter of the English alphabet. */
	private boolean isEnglishLetter(char ch) {
		return (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z');
	}

	/*
	 * Checks the guess against the secret word. A correct letter is
	 * shown in every place it appears (guessing it again changes
	 * nothing). A wrong letter costs a guess every time, even if it
	 * was already tried, and adds a body part to the picture.
	 */
	private void processGuess(char letter) {
		if (secretWord.indexOf(letter) != -1) {
			println("That guess is correct.");
			currentWord = revealLetter(letter);
			canvas.displayWord(currentWord);
		} else {
			println("There are no " + letter + "'s in the word.");
			guessesLeft--;
			canvas.noteIncorrectGuess(letter);
		}
	}

	/** Returns the current word with every place of the letter filled in. */
	private String revealLetter(char letter) {
		String result = "";
		for (int i = 0; i < secretWord.length(); i++) {
			if (secretWord.charAt(i) == letter) {
				result += letter;
			} else {
				result += currentWord.charAt(i);
			}
		}
		return result;
	}

	/** Returns true once every letter of the secret word has been found. */
	private boolean isWordGuessed() {
		return currentWord.equals(secretWord);
	}

	/** Prints the win or lose message at the end of the game. */
	private void printResult() {
		if (isWordGuessed()) {
			println("You guessed the word: " + secretWord);
			println("You win.");
		} else {
			println("You're completely hung.");
			println("The word was: " + secretWord);
			println("You lose.");
		}
	}

	/* Instance variables */
	private HangmanCanvas canvas;
	private HangmanLexicon lexicon;
	private RandomGenerator rgen = RandomGenerator.getInstance();

	private String secretWord;
	private String currentWord;
	private int guessesLeft;
}
