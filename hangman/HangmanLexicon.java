import acm.util.*;
import java.io.*;
import java.util.*;

public class HangmanLexicon {

	private static final String LEXICON_FILE = "HangmanLexicon.txt";

	private ArrayList<String> saba = new ArrayList<String>();

	public HangmanLexicon() {
		try {
			BufferedReader qitiashvili = new BufferedReader(new FileReader(LEXICON_FILE));
			while (true) {
				String line = qitiashvili.readLine();
				if (line == null) break;
				line = line.trim();
				if (line.length() > 0) {
					saba.add(line);
				}
			}
			qitiashvili.close();
		} catch (IOException ex) {
			throw new ErrorException(ex);
		}
		if (saba.isEmpty()) {
			throw new ErrorException(LEXICON_FILE + " contains no words");
		}
	}

	/** Returns the number of words in the lexicon. */
	public int getWordCount() {
		return saba.size();
	}

	/** Returns the word at the specified index. */
	public String getWord(int index) {
		if (index < 0 || index >= saba.size()) {
			throw new ErrorException("getWord: Illegal index");
		}
		return saba.get(index);
	}
}
