/*
 * File: HangmanCanvas.java
 * ------------------------
 * This file keeps track of the Hangman display: the scaffold, the
 * body parts added after each wrong guess, the current state of the
 * secret word and the list of incorrect guesses.
 */

import acm.graphics.*;

public class HangmanCanvas extends GCanvas {

	/** Resets the display so that only the scaffold appears */
	public void reset() {
		removeAll();
		incorrectGuesses = "";
		incorrectCount = 0;
		computeLayout();
		drawScaffold();

		wordLabel = new GLabel("");
		wordLabel.setFont(WORD_FONT);
		add(wordLabel, scaffoldX, scaffoldTop + SCAFFOLD_HEIGHT + WORD_LABEL_OFFSET);

		guessesLabel = new GLabel("");
		guessesLabel.setFont(GUESSES_FONT);
		add(guessesLabel, scaffoldX, wordLabel.getY() + GUESSES_LABEL_OFFSET);
	}

	/**
	 * Updates the word on the screen to correspond to the current
	 * state of the game.  The argument string shows what letters have
	 * been guessed so far; unguessed letters are indicated by hyphens.
	 */
	public void displayWord(String word) {
		wordLabel.setLabel(word);
	}

	/**
	 * Updates the display to correspond to an incorrect guess by the
	 * user.  Calling this method causes the next body part to appear
	 * on the scaffold and adds the letter to the list of incorrect
	 * guesses that appears at the bottom of the window.
	 */
	public void noteIncorrectGuess(char letter) {
		incorrectGuesses += letter;
		guessesLabel.setLabel(incorrectGuesses);
		incorrectCount++;
		drawBodyPart(incorrectCount);
	}

	/*
	 * Works out where the figure goes. The centre line of the body is
	 * the horizontal centre of the canvas. The scaffold sits a little
	 * above the vertical centre so the two labels fit underneath it.
	 */
	private void computeLayout() {
		double width = getWidth();
		double height = getHeight();
		if (width <= 0) width = DEFAULT_WIDTH;
		if (height <= 0) height = DEFAULT_HEIGHT;

		centerX = width / 2;
		scaffoldX = centerX - BEAM_LENGTH;
		double pictureHeight = SCAFFOLD_HEIGHT + LABEL_AREA_HEIGHT;
		scaffoldTop = Math.max(MIN_TOP_MARGIN, (height - pictureHeight) / 2);

		headTop = scaffoldTop + ROPE_LENGTH;
		bodyTop = headTop + 2 * HEAD_RADIUS;
		shoulderY = bodyTop + ARM_OFFSET_FROM_HEAD;
		hipY = bodyTop + BODY_LENGTH;
		footY = hipY + LEG_LENGTH;
	}

	/** Draws the scaffold, the beam and the rope. */
	private void drawScaffold() {
		addLine(scaffoldX, scaffoldTop, scaffoldX, scaffoldTop + SCAFFOLD_HEIGHT);
		addLine(scaffoldX, scaffoldTop, centerX, scaffoldTop);
		addLine(centerX, scaffoldTop, centerX, headTop);
	}

	/** Draws the body part that matches the given number of wrong guesses. */
	private void drawBodyPart(int count) {
		switch (count) {
			case 1: drawHead(); break;
			case 2: drawBody(); break;
			case 3: drawArm(-1); break;
			case 4: drawArm(+1); break;
			case 5: drawLeg(-1); break;
			case 6: drawLeg(+1); break;
			case 7: drawFoot(-1); break;
			case 8: drawFoot(+1); break;
			default: break;
		}
	}

	private void drawHead() {
		add(new GOval(centerX - HEAD_RADIUS, headTop, 2 * HEAD_RADIUS, 2 * HEAD_RADIUS));
	}

	private void drawBody() {
		addLine(centerX, bodyTop, centerX, hipY);
	}

	/*
	 * Draws one arm. The side is -1 for the left arm and +1 for the
	 * right arm: an upper arm going out from the shoulder, then a lower
	 * arm hanging straight down from its end.
	 */
	private void drawArm(int side) {
		double handX = centerX + side * UPPER_ARM_LENGTH;
		addLine(centerX, shoulderY, handX, shoulderY);
		addLine(handX, shoulderY, handX, shoulderY + LOWER_ARM_LENGTH);
	}

	/*
	 * Draws one leg (-1 = left, +1 = right): a hip segment going out
	 * from the bottom of the body, then the leg going straight down.
	 */
	private void drawLeg(int side) {
		double legX = centerX + side * HIP_WIDTH;
		addLine(centerX, hipY, legX, hipY);
		addLine(legX, hipY, legX, footY);
	}

	/** Draws one foot (-1 = left, +1 = right), pointing outwards. */
	private void drawFoot(int side) {
		double legX = centerX + side * HIP_WIDTH;
		addLine(legX, footY, legX + side * FOOT_LENGTH, footY);
	}

	private void addLine(double x0, double y0, double x1, double y1) {
		add(new GLine(x0, y0, x1, y1));
	}

	/* Constants for the simple version of the picture (in pixels) */
	private static final int SCAFFOLD_HEIGHT = 360;
	private static final int BEAM_LENGTH = 144;
	private static final int ROPE_LENGTH = 18;
	private static final int HEAD_RADIUS = 36;
	private static final int BODY_LENGTH = 144;
	private static final int ARM_OFFSET_FROM_HEAD = 28;
	private static final int UPPER_ARM_LENGTH = 72;
	private static final int LOWER_ARM_LENGTH = 44;
	private static final int HIP_WIDTH = 36;
	private static final int LEG_LENGTH = 108;
	private static final int FOOT_LENGTH = 28;

	/* Constants for the labels under the scaffold */
	private static final String WORD_FONT = "SansSerif-36";
	private static final String GUESSES_FONT = "SansSerif-16";
	private static final int WORD_LABEL_OFFSET = 50;
	private static final int GUESSES_LABEL_OFFSET = 30;
	private static final int LABEL_AREA_HEIGHT = WORD_LABEL_OFFSET + GUESSES_LABEL_OFFSET + 10;
	private static final int MIN_TOP_MARGIN = 10;

	/* Size used if the canvas has not been laid out yet */
	private static final int DEFAULT_WIDTH = 377;
	private static final int DEFAULT_HEIGHT = 492;

	/* Instance variables */
	private GLabel wordLabel;
	private GLabel guessesLabel;
	private String incorrectGuesses = "";
	private int incorrectCount = 0;

	/* Positions worked out in computeLayout() */
	private double centerX;
	private double scaffoldX;
	private double scaffoldTop;
	private double headTop;
	private double bodyTop;
	private double shoulderY;
	private double hipY;
	private double footY;
}
