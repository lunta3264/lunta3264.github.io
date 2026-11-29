# How the Hangman Project Works

This project is Assignment #4: a Hangman game written with the ACM Java library. It has three classes:

| File | Part of the assignment | Job |
|---|---|---|
| `Hangman.java` | Part I | The main program. It runs the game in the console: picks the word, reads guesses, counts mistakes, prints messages. |
| `HangmanCanvas.java` | Part II | The graphics window on the right. It draws the scaffold, the body parts, the word and the wrong letters. |
| `HangmanLexicon.java` | Part III | The word list. It reads all words from `HangmanLexicon.txt`. |

`Hangman` is the only class that talks to the other two. It asks `HangmanLexicon` for words and tells `HangmanCanvas` what to draw. The canvas and the lexicon don't know about each other.

---

## Variable names

Some variables have custom names. This is what each one holds:

| File | Variable | What it holds |
|---|---|---|
| `Hangman.java` | `saba` | The secret word, in upper case (for example `"FUZZY"`). |
| `Hangman.java` | `superBiba` | How many wrong guesses the player has left (starts at 8). |
| `Hangman.java` | `qitiashvili` | Inside `revealLetter`: the new version of the word being built letter by letter. |
| `HangmanCanvas.java` | `qitiashvili` | The wrong letters guessed so far (for example `"AEIOSTRN"`). |
| `HangmanCanvas.java` | `superBiba` | How many wrong guesses have been drawn (0 to 8). |
| `HangmanLexicon.java` | `saba` | The `ArrayList` with every word from the file. |
| `HangmanLexicon.java` | `qitiashvili` | The `BufferedReader` that reads the file. |

Other important variables in `Hangman.java`:

- `currentWord`: what the player sees, for example `-U---`. Every letter not guessed yet is a hyphen.
- `canvas`: the `HangmanCanvas` object.
- `lexicon`: the `HangmanLexicon` object.
- `rgen`: the random number generator used to pick the word.

---

## Step by step: what happens when you run the program

### Step 1: `init()` adds the canvas

Before anything else, ACM calls `init()`:

```java
canvas = new HangmanCanvas();
add(canvas);
```

`Hangman` is a `ConsoleProgram`, so the console is already on the left half of the window. `add(canvas)` puts the graphics canvas on the right half.

### Step 2: `run()` loads the words and greets the player

```java
lexicon = new HangmanLexicon();
println("Welcome to Hangman!");
playGame();
```

Creating the `HangmanLexicon` reads the word file (see Step 9). This happens only once, before the game starts.

### Step 3: `setUpGame()` prepares a new game

1. `pickSecretWord()` picks a random index from `0` to `getWordCount() - 1`. It takes the word at that index and makes it upper case. The result goes into `saba`.
2. `hideWord(saba)` builds a string of hyphens with the same length, for example `FUZZY` becomes `-----`. The result goes into `currentWord`.
3. `superBiba` is set to `MAX_GUESSES` (8).
4. `canvas.reset()` clears the picture and draws an empty scaffold.
5. `canvas.displayWord(currentWord)` shows the hyphens under the scaffold.

### Step 4: The game loop

`playGame()` repeats these steps while the player still has guesses left **and** hasn't found the word yet:

```java
while (superBiba > 0 && !isWordGuessed()) {
    printStatus();
    char guess = readGuess();
    processGuess(guess);
}
printResult();
```

### Step 5: `printStatus()` shows the current state

It prints the word so far and how many guesses are left:

```
The word now looks like this: -U---
You have 4 guesses left.
```

When only one guess is left it prints `You have only one guess left.` instead.

### Step 6: `readGuess()` reads a valid letter

1. It asks `Your guess: ` and reads a line. Spaces around the input are removed with `trim()`.
2. The input is accepted only if it is **exactly one English letter** (`a`–`z` or `A`–`Z`).
3. Anything else gets this message and another try: an empty line, `ab`, `7`, `?` or a Georgian letter.
   `Illegal guess. Please enter a single letter (A-Z).`
4. The letter is returned in upper case. That way `a` and `A` count as the same guess.

### Step 7: `processGuess()` checks the letter

**If the letter is in the word** (`saba.indexOf(letter) != -1`):

1. It prints `That guess is correct.`
2. `revealLetter(letter)` builds a new `currentWord`. It goes through `saba` one position at a time. Where `saba` has the guessed letter, it puts that letter. Everywhere else it keeps what `currentWord` already had. For example, guessing `U` in `FUZZY` turns `-----` into `-U---`.
3. `canvas.displayWord(currentWord)` updates the big label on the canvas.

Guessing a correct letter a second time costs nothing. The word doesn't change and no guess is lost.

**If the letter is not in the word:**

1. It prints `There are no X's in the word.`
2. `superBiba` goes down by 1.
3. `canvas.noteIncorrectGuess(letter)` draws the next body part and adds the letter to the wrong-letters label.

Guessing the same wrong letter again counts as another mistake, as the assignment asks.

### Step 8: `printResult()` ends the game

The loop stops in one of two cases. `isWordGuessed()` checks whether `currentWord` equals `saba`.

- **Win** (every letter found):
  ```
  You guessed the word: COMPUTER
  You win.
  ```
- **Lose** (8 mistakes):
  ```
  You're completely hung.
  The word was: FUZZY
  You lose.
  ```

### Step 9: How `HangmanLexicon` reads the words

The constructor does the Part III work:

1. It opens `HangmanLexicon.txt` with a `BufferedReader` (stored in `qitiashvili`).
2. It reads the file line by line with `readLine()` until it returns `null` (end of file).
3. Each line is trimmed. Non-empty lines are added to the `ArrayList` `saba`.
4. It closes the file.
5. If the file is missing or can't be read, it throws an `ErrorException` with the reason. It does the same if the file has no words.

After that, the two public methods just use the list:

- `getWordCount()` returns `saba.size()`.
- `getWord(index)` returns `saba.get(index)`. It throws `ErrorException("getWord: Illegal index")` if the index is out of range.

`HangmanLexicon.txt` must be in the project's main folder, the same place it is in the starter project.

---

## How `HangmanCanvas` draws the picture

### `reset()`

1. `removeAll()` deletes everything drawn in the previous game.
2. It resets `qitiashvili` (the wrong letters) to `""` and `superBiba` (the mistake count) to 0.
3. `computeLayout()` works out where everything goes (see below).
4. `drawScaffold()` draws three lines: the tall post, the beam across the top and the short rope.
5. It creates two empty `GLabel`s under the scaffold:
   - the big word label (`SansSerif-36`)
   - the small wrong-letters label (`SansSerif-16`)

### `computeLayout()`: where things go

The assignment gives the sizes but not the positions, so they are calculated from the canvas size:

| Position | Formula |
|---|---|
| Body centre line (`centerX`) | canvas width / 2, so the body is centred horizontally |
| Scaffold post (`scaffoldX`) | `centerX - BEAM_LENGTH`, so the beam ends right above the body |
| Top of scaffold (`scaffoldTop`) | `(height - 450) / 2`, but never less than 10. The 450 is the scaffold (360) plus room for the labels (90), so the scaffold sits a bit above centre. |
| Top of head (`headTop`) | `scaffoldTop + ROPE_LENGTH` |
| Top of body (`bodyTop`) | `headTop + 2 * HEAD_RADIUS` |
| Shoulders (`shoulderY`) | `bodyTop + ARM_OFFSET_FROM_HEAD` |
| Hips (`hipY`) | `bodyTop + BODY_LENGTH` |
| Feet (`footY`) | `hipY + LEG_LENGTH` |

If the window hasn't been laid out yet (width or height is 0), it uses a default size of 377 × 492.

### `displayWord(word)`

This changes the text of the big label to `word`.

### `noteIncorrectGuess(letter)`

1. It adds `letter` to `qitiashvili` and shows it in the small label.
2. It adds 1 to `superBiba`.
3. It calls `drawBodyPart(superBiba)`, which draws the part for that mistake number:

| Mistake | Body part | How it is drawn |
|---|---|---|
| 1 | Head | `GOval`: a circle with radius 36 hanging from the rope |
| 2 | Body | A vertical line from the bottom of the head down to the hips |
| 3 | Left arm | A horizontal line out from the shoulder, then a short line straight down |
| 4 | Right arm | The same, on the right side |
| 5 | Left leg | A short horizontal hip line, then the leg straight down |
| 6 | Right leg | The same, on the right side |
| 7 | Left foot | A short horizontal line pointing outwards |
| 8 | Right foot | The same, on the right side |

The left and right versions use the same method. A `side` value of `-1` draws on the left and `+1` draws on the right, so `drawArm`, `drawLeg` and `drawFoot` each handle both sides.

---

## Example game

The secret word is `FUZZY`:

| Guess | Console says | Guesses left | Canvas |
|---|---|---|---|
| (start) | `-----` | 8 | empty scaffold |
| A | There are no A's in the word. | 7 | head |
| E | There are no E's in the word. | 6 | + body |
| I | There are no I's in the word. | 5 | + left arm |
| O | There are no O's in the word. | 4 | + right arm |
| U | That guess is correct. | 4 | word becomes `-U---` |
| S | There are no S's in the word. | 3 | + left leg |
| T | There are no T's in the word. | 2 | + right leg |
| R | There are no R's in the word. | 1 | + left foot |
| N | There are no N's in the word. | 0 | + right foot → **You lose.** |

The wrong-letters label ends up showing `AEIOSTRN`.

---

## How to run it

1. Put `Hangman.java`, `HangmanCanvas.java` and `HangmanLexicon.java` in the starter project. Replace the stub files.
2. Make sure `acm.jar` is on the build path and `HangmanLexicon.txt` is in the project's main folder. The starter project already has both.
3. Run `Hangman` as a Java application or applet.
