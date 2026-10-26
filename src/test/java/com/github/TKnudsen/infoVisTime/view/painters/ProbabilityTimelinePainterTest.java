package com.github.TKnudsen.infoVisTime.view.painters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

import org.junit.Test;

/**
 * <p>Pixel-level tests of probability heights, category boundaries, missing
 * values, clipping and graphics ownership without application or model types.</p>
 *
 * @version 1.0
 * @since 2026
 */
public class ProbabilityTimelinePainterTest {

	/** Categories change at cell boundaries without blending their probabilities or colors. */
	@Test
	public void heightUsesProbabilityAndCategoryBoundaries() {
		var painter = new ProbabilityTimelinePainter(2, frame -> frame, frame -> frame == 0 ? Color.RED : Color.BLUE,
				frame -> frame == 0 ? 0.25 : 0.75);
		BufferedImage image = paint(painter, 100, 40);
		assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(25, 20));
		assertEquals(Color.RED.getRGB(), image.getRGB(25, 35));
		assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(75, 5));
		assertEquals(Color.BLUE.getRGB(), image.getRGB(75, 15));
		assertEquals(Color.RED.getRGB(), image.getRGB(49, 35));
		assertEquals(Color.BLUE.getRGB(), image.getRGB(50, 15));
	}

	/** Within one category the area connects sample centers linearly. */
	@Test
	public void interpolatesOnlyWithinOneCategory() {
		var painter = new ProbabilityTimelinePainter(2, frame -> "A", frame -> Color.RED, frame -> frame == 0 ? 0.25 : 0.75);
		BufferedImage image = paint(painter, 100, 40);
		assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(25, 15));
		assertEquals(Color.RED.getRGB(), image.getRGB(75, 15));
		assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(50, 18));
		assertEquals(Color.RED.getRGB(), image.getRGB(50, 23));
	}

	/** Missing and invalid values remain transparent rather than becoming full-height predictions. */
	@Test
	public void leavesGapsForUnknownInvalidAndZeroProbability() {
		double[] values = { 0.5, Double.NaN, -0.1, 1.1, Double.POSITIVE_INFINITY, 0, 1 };
		var painter = new ProbabilityTimelinePainter(values.length, frame -> "A", frame -> Color.RED, frame -> values[frame]);
		BufferedImage image = paint(painter, 140, 40);
		assertEquals(Color.RED.getRGB(), image.getRGB(10, 35));
		for (int index = 1; index <= 5; index++) {
			assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(index * 20 + 10, 35));
		}
		assertEquals(Color.RED.getRGB(), image.getRGB(139, 0));
	}

	/** Empty timelines and null colors draw nothing; a single frame spans the whole width. */
	@Test
	public void handlesEmptySingleFrameAndNullColors() {
		var empty = new ProbabilityTimelinePainter(0, frame -> "A", frame -> Color.RED, frame -> 1);
		assertEquals(Color.DARK_GRAY.getRGB(), paint(empty, 20, 20).getRGB(10, 10));
		var single = new ProbabilityTimelinePainter(1, frame -> "A", frame -> Color.BLUE, frame -> 0.5);
		BufferedImage image = paint(single, 20, 20);
		assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(19, 5));
		assertEquals(Color.BLUE.getRGB(), image.getRGB(19, 15));
		var uncolored = new ProbabilityTimelinePainter(1, frame -> "A", frame -> null, frame -> 1);
		assertEquals(Color.DARK_GRAY.getRGB(), paint(uncolored, 20, 20).getRGB(10, 10));
		assertThrows(IllegalArgumentException.class, () -> new ProbabilityTimelinePainter(-1, frame -> "A", frame -> Color.RED, frame -> 1));
	}

	/** Drawing respects the caller's clip and leaves its graphics state unchanged. */
	@Test
	public void preservesGraphicsAndClipsToBounds() {
		BufferedImage image = new BufferedImage(30, 30, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = image.createGraphics();
		try {
			graphics.setColor(Color.DARK_GRAY);
			graphics.fillRect(0, 0, 30, 30);
			graphics.setColor(Color.MAGENTA);
			graphics.setClip(0, 0, 15, 30);
			var before = graphics.getClipBounds();
			var painter = new ProbabilityTimelinePainter(1, frame -> "A", frame -> Color.RED, frame -> 1);
			painter.setRectangle(new Rectangle2D.Float(5, 5, 20, 20));
			painter.draw(graphics);
			assertSame(Color.MAGENTA, graphics.getColor());
			assertEquals(before, graphics.getClipBounds());
			assertEquals(Color.RED.getRGB(), image.getRGB(10, 10));
			assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(20, 10));
			assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(10, 2));
		} finally {
			graphics.dispose();
		}
	}

	/** Draws against a visible background so unfilled regions are observable. */
	private static BufferedImage paint(ProbabilityTimelinePainter painter, int width, int height) {
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = image.createGraphics();
		try {
			graphics.setColor(Color.DARK_GRAY);
			graphics.fillRect(0, 0, width, height);
			painter.setRectangle(new Rectangle2D.Float(0, 0, width, height));
			painter.draw(graphics);
		} finally {
			graphics.dispose();
		}
		return image;
	}
}
