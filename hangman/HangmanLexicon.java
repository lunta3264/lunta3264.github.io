/*
 * File: HangmanLexicon.java
 * -------------------------
 * This file contains the HangmanLexicon class (Part III of the
 * assignment). Instead of using a fixed list of ten words, the
 * constructor reads the whole lexicon from the file
 * HangmanLexicon.txt, one word per line, and stores it in an
 * ArrayList. getWordCount() and getWord() then work on that list.
 */

import acm.util.*;
import java.io.*;
import java.util.*;

public class HangmanLexicon {

	/** Name of the file that holds the word list. */
	private static final String LEXICON_FILE = "HangmanLexicon.txt";

	/** The words read from the lexicon file. */
	private ArrayList<String> words = new ArrayList<String>();

	/**
	 * Creates the lexicon by opening HangmanLexicon.txt with a
	 * BufferedReader and storing each non-empty line in the list.
	 */
	public HangmanLexicon() {
		BufferedReader rd = null;
		try {
			rd = new BufferedReader(new FileReader(LEXICON_FILE));
			while (true) {
				String line = rd.readLine();
				if (line == null) break;
				line = line.trim();
				if (line.length() > 0) {
					words.add(line);
				}
			}
		} catch (IOException ex) {
			throw new ErrorException(ex);
		} finally {
			closeQuietly(rd);
		}
		if (words.isEmpty()) {
			throw new ErrorException(LEXICON_FILE + " contains no words");
		}
	}

	/** Returns the number of words in the lexicon. */
	public int getWordCount() {
		return words.size();
	}

	/** Returns the word at the specified index. */
	public String getWord(int index) {
		if (index < 0 || index >= words.size()) {
			throw new ErrorException("getWord: Illegal index");
		}
		return words.get(index);
	}

	/** Closes the reader, ignoring any error that happens while closing. */
	private void closeQuietly(BufferedReader rd) {
		if (rd == null) return;
		try {
			rd.close();
		} catch (IOException ex) {
			/* Nothing useful can be done here. */
		}
	}
}
