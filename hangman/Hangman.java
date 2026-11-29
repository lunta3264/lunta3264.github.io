import acm.program.*;
import acm.util.*;

public class Hangman extends ConsoleProgram {

	private static final int MAX_GUESSES = 8;
	private static final char HIDDEN_LETTER = '-';

	public void init() {
		canvas = new HangmanCanvas();
		add(canvas);
	}

	public void run() {
		lexicon = new HangmanLexicon();
		println("Welcome to Hangman!");
		playGame();
	}

	private void playGame() {
		setUpGame();
		while (superBiba > 0 && !isWordGuessed()) {
			printStatus();
			char guess = readGuess();
			processGuess(guess);
		}
		printResult();
	}

	private void setUpGame() {
		saba = pickSecretWord();
		currentWord = hideWord(saba);
		superBiba = MAX_GUESSES;
		canvas.reset();
		canvas.displayWord(currentWord);
	}

	private String pickSecretWord() {
		int index = rgen.nextInt(0, lexicon.getWordCount() - 1);
		return lexicon.getWord(index).toUpperCase();
	}

	private String hideWord(String word) {
		String result = "";
		for (int i = 0; i < word.length(); i++) {
			result += HIDDEN_LETTER;
		}
		return result;
	}

	private void printStatus() {
		println("The word now looks like this: " + currentWord);
		if (superBiba == 1) {
			println("You have only one guess left.");
		} else {
			println("You have " + superBiba + " guesses left.");
		}
	}

	private char readGuess() {
		while (true) {
			String line = readLine("Your guess: ").trim();
			if (line.length() == 1 && isEnglishLetter(line.charAt(0))) {
				return Character.toUpperCase(line.charAt(0));
			}
			println("Illegal guess. Please enter a single letter (A-Z).");
		}
	}

	private boolean isEnglishLetter(char ch) {
		return (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z');
	}

	private void processGuess(char letter) {
		if (saba.indexOf(letter) != -1) {
			println("That guess is correct.");
			currentWord = revealLetter(letter);
			canvas.displayWord(currentWord);
		} else {
			println("There are no " + letter + "'s in the word.");
			superBiba--;
			canvas.noteIncorrectGuess(letter);
		}
	}

	private String revealLetter(char letter) {
		String qitiashvili = "";
		for (int i = 0; i < saba.length(); i++) {
			if (saba.charAt(i) == letter) {
				qitiashvili += letter;
			} else {
				qitiashvili += currentWord.charAt(i);
			}
		}
		return qitiashvili;
	}

	private boolean isWordGuessed() {
		return currentWord.equals(saba);
	}

	private void printResult() {
		if (isWordGuessed()) {
			println("You guessed the word: " + saba);
			println("You win.");
		} else {
			println("You're completely hung.");
			println("The word was: " + saba);
			println("You lose.");
		}
	}

	private HangmanCanvas canvas;
	private HangmanLexicon lexicon;
	private RandomGenerator rgen = RandomGenerator.getInstance();

	private String saba;
	private String currentWord;
	private int superBiba;
}
