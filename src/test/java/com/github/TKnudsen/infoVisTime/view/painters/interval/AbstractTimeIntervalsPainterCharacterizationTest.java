package com.github.TKnudsen.infoVisTime.view.painters.interval;

import static org.junit.Assert.assertTrue;

import java.awt.geom.Rectangle2D;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;

/**
 * <p>
 * Pins down the off-by-one in {@code computePixelRange}: the rightmost pixel
 * column of {@link AbstractTimeIntervalsPainter#pixelColorArray} was
 * unreachable for any {@link TimeInterval} extending to or past the visible
 * window's right edge, since the range's upper bound was clamped to
 * {@code pixelColorArray.length - 1} while every consumer's loop is
 * exclusive of that bound ({@code j < pixelRange[1]}).
 * </p>
 */
public class AbstractTimeIntervalsPainterCharacterizationTest {

	private static final long START_TIME = 0L;
	private static final long END_TIME = 1000L;
	private static final int RECTANGLE_WIDTH = 100;

	@Test
	public void intervalReachingTheRightEdge_incrementsTheRightmostPixelColumn() {
		List<TimeInterval> intervals = Arrays.asList(new TimeInterval(START_TIME, END_TIME));

		TimeIntervalsHistogramPainter painter = new TimeIntervalsHistogramPainter(START_TIME, END_TIME, intervals);
		painter.setRectangle(new Rectangle2D.Double(0, 0, RECTANGLE_WIDTH, 50));

		assertTrue("rightmost pixel column should be covered by an interval reaching the window's right edge",
				painter.pixelColorArray[painter.pixelColorArray.length - 1] > 0);
	}

	@Test
	public void intervalReachingTheRightEdge_marksTheRightmostPixelColumnAsSelectedOverlap() {
		List<TimeInterval> intervals = Arrays.asList(new TimeInterval(START_TIME, END_TIME));

		TimeIntervalsHistogramPainter painter = new TimeIntervalsHistogramPainter(START_TIME, END_TIME, intervals);
		painter.setSelectedFunction(interval -> true);
		painter.setRectangle(new Rectangle2D.Double(0, 0, RECTANGLE_WIDTH, 50));

		boolean[] selectedOverlap = painter.computePixelHasSelectedOverlap();

		assertTrue("rightmost pixel column should be marked as selected-overlap too",
				selectedOverlap[selectedOverlap.length - 1]);
	}
}
