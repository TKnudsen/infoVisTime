package com.github.TKnudsen.infoVisTime.view.painters.interval;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.Test;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalPainter;
import com.github.TKnudsen.infoVisTime.view.painters.axis.DurationAxisPainter;

/**
 * <p>
 * Verifies interval-axis replacement, narrow histograms and signed duration labels.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class IntervalAndDurationRegressionTest {

	private static class Duration extends DurationAxisPainter {
		Duration(long min, long max) { super(min, max); }
		List<String> ticks() {
			calculateMarkerPositions(0, 100, 5);
			return markerPositionsWithLabels.stream().map(entry -> entry.getValue()).toList();
		}
		String tooltip(long value) { return formatTooltipValue(value); }
	}

	@Test
	public void replacingIntervalAxisUpdatesCountsMediansAndSelectionTogether() {
		var interval = new TimeInterval(50L, 80L);
		var painter = new TimeIntervalsHistogramPainter(0, 100, List.of(interval));
		painter.setRectangle(new Rectangle2D.Double(0, 0, 200, 100));
		painter.setXAxisPainter(new XAxisNumericalPainter<Long>(0L, 200L));
		int first = 0;
		while (painter.pixelColorArray[first] == 0)
			first++;
		assertEquals(painter.getXPositionEncodingFunction().apply(50L), first, 1);
		assertEquals(0.25, painter.relativeMedianStart, 0);
		assertEquals(List.of(interval), painter.getElementsInRectangle(new Rectangle2D.Double(49, 0, 32, 100)));
		painter.setSelectedFunction(value -> true);
		assertTrue(painter.computePixelHasSelectedOverlap()[first]);
	}

	@Test(expected = NullPointerException.class)
	public void nullReplacementAxisIsRejected() {
		new TimeIntervalsHistogramPainter(0, 100, List.of()).setXAxisPainter(null);
	}

	@Test
	public void singleColumnHistogramIsVisibleAndRespondsToSelection() {
		var painter = new TimeIntervalsHistogramPainter(0, 1000, List.of(new TimeInterval(500L, 511L)));
		painter.setRectangle(new Rectangle2D.Double(0, 0, 100, 100));
		assertEquals(1, java.util.Arrays.stream(painter.pixelColorArray).filter(count -> count > 0).count());
		painter.setPaint(Color.MAGENTA);
		painter.setSelectionColor(Color.BLUE);
		assertHistogramColor(painter, Color.MAGENTA);
		painter.setSelectedFunction(interval -> true);
		assertHistogramColor(painter, Color.BLUE);
	}

	@Test
	public void histogramReachingTheEndPaintsTheTerminalColumn() {
		var painter = new TimeIntervalsHistogramPainter(0, 1000, List.of(new TimeInterval(0L, 1000L)));
		painter.setRectangle(new Rectangle2D.Double(0, 0, 100, 100));
		painter.setPaint(Color.MAGENTA);
		BufferedImage image = drawHistogram(painter);
		assertEquals(Color.MAGENTA.getRGB(), image.getRGB(painter.pixelColorArray.length - 1, 50));
	}

	private static void assertHistogramColor(TimeIntervalsHistogramPainter painter, Color expected) {
		BufferedImage image = drawHistogram(painter);
		int colored = 0;
		for (int x = 0; x < image.getWidth(); x++)
			for (int y = 0; y < image.getHeight(); y++)
				if (image.getRGB(x, y) == expected.getRGB())
					colored++;
		assertTrue("The occupied histogram column must be drawn", colored > 0);
	}

	private static BufferedImage drawHistogram(TimeIntervalsHistogramPainter painter) {
		BufferedImage image = new BufferedImage(110, 110, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try {
			painter.drawContent(graphics);
		} finally {
			graphics.dispose();
		}
		return image;
	}

	@Test
	public void negativeDurationTicksStartAtTheFirstMultipleInsideTheRange() {
		assertEquals(List.of("-2 s", "-1 s", "0 s", "1 s", "2 s"), new Duration(-2500, 2500).ticks());
		assertEquals(List.of("-2000 ms", "-1000 ms", "0 ms", "1000 ms", "2000 ms"),
				new Duration(-2000, 2000).ticks());
		assertEquals(List.of("0 s", "1 s", "2 s", "3 s", "4 s", "5 s"), new Duration(0, 5000).ticks());
	}

	@Test
	public void durationTooltipsPreserveSignWithoutOverflow() {
		var axis = new Duration(-2500, 2500);
		assertEquals("-1s 500ms", axis.tooltip(-1500));
		assertEquals("1s 500ms", axis.tooltip(1500));
		assertEquals("-1ms", axis.tooltip(-1));
		assertEquals("0ms", axis.tooltip(0));
		assertEquals("-106751991167d 7h 12min 55s 808ms", axis.tooltip(Long.MIN_VALUE));
	}
}
