package com.github.TKnudsen.infoVisTime.view.painters.uncertainty;

import static org.junit.Assert.assertEquals;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunction;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * <p>
 * Verifies timestamp-aligned uncertainty arrows independently of curve aggregation and missing bounds.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class UncertaintyArrowRegressionTest {

	@Test
	public void denseSeriesRetainsArrowsWhenItsCurveIsAggregated() {
		var painter = new ArrowValueUncertaintyRangePainter(series(List.of(0L, 1L, 2L), 5d, 5d, 5d),
				series(List.of(0L, 1L, 2L), 1d, 1d, 1d), series(List.of(0L, 1L, 2L), 9d, 9d, 9d));
		painter.setYPositionEncodingFunction(new PositionEncodingFunction(0d, 10d, 10d, 110d, true));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 2, 100));
		var image = render(painter);
		assertEquals(Color.BLUE.getRGB(), image.getRGB(11, 80));
		assertEquals(Color.ORANGE.getRGB(), image.getRGB(11, 40));
		painter.setEnableVisualAggregationX(false);
		image = render(painter);
		assertEquals(Color.BLUE.getRGB(), image.getRGB(11, 80));
	}

	@Test
	public void partialBoundsOnlyDrawArrowsAtExactMatchingTimestamps() {
		var painter = create(series(List.of(0L, 10L, 20L), 5d, 5d, 5d),
				series(List.of(0L, 20L), 1d, 1d), series(List.of(10L, 20L), 9d, 9d));
		var image = render(painter);
		assertEquals(Color.BLUE.getRGB(), image.getRGB(20, 80));
		assertEquals(Color.WHITE.getRGB(), image.getRGB(60, 80));
		assertEquals(Color.ORANGE.getRGB(), image.getRGB(60, 40));
		assertEquals(Color.WHITE.getRGB(), image.getRGB(20, 40));
	}

	@Test
	public void equalLengthShiftedBoundsAreNotPairedByIndex() {
		var painter = create(series(List.of(0L, 10L, 20L), 5d, 5d, 5d),
				series(List.of(10L, 20L, 30L), 1d, 1d, 1d), series(List.of(10L, 20L, 30L), 9d, 9d, 9d));
		var image = render(painter);
		assertEquals(Color.WHITE.getRGB(), image.getRGB(20, 80));
		assertEquals(Color.BLUE.getRGB(), image.getRGB(60, 80));
		assertEquals(Color.ORANGE.getRGB(), image.getRGB(100, 40));
	}

	@Test
	public void missingMainAndBoundValuesAreSkippedIndependently() {
		var lower = series(List.of(0L, 10L, 20L), -999d, null, 1d);
		lower.setMissingValueIndicator(-999d);
		var painter = create(series(List.of(0L, 10L, 20L), 5d, 5d, Double.NaN), lower,
				series(List.of(0L, 10L, 20L), 9d, Double.POSITIVE_INFINITY, 9d));
		painter.setDrawNaN(false);
		var image = render(painter);
		assertEquals(Color.WHITE.getRGB(), image.getRGB(20, 80));
		assertEquals(Color.WHITE.getRGB(), image.getRGB(60, 80));
		assertEquals(Color.WHITE.getRGB(), image.getRGB(100, 80));
		assertEquals(Color.ORANGE.getRGB(), image.getRGB(20, 40));
		assertEquals(Color.WHITE.getRGB(), image.getRGB(60, 40));
		assertEquals(Color.WHITE.getRGB(), image.getRGB(100, 40));
	}

	@Test
	public void selectionIsDrawnAfterBoundsAndArrows() {
		var painter = create(series(List.of(0L, 10L, 20L), 5d, 5d, 5d),
				series(List.of(0L, 10L, 20L), 1d, 1d, 1d), series(List.of(0L, 10L, 20L), 9d, 9d, 9d));
		painter.setSelectedFunctionLong(t -> t == 10L);
		painter.setSelectionColor(Color.MAGENTA);
		assertEquals(Color.MAGENTA.getRGB(), render(painter).getRGB(60, 60));
	}

	private static ArrowValueUncertaintyRangePainter create(TimeSeriesUnivariate main,
			TimeSeriesUnivariate lower, TimeSeriesUnivariate upper) {
		var painter = new ArrowValueUncertaintyRangePainter(main, lower, upper);
		painter.setXPositionEncodingFunction(new PositionEncodingFunction(0d, 20d, 20d, 100d));
		painter.setYPositionEncodingFunction(new PositionEncodingFunction(0d, 10d, 10d, 110d, true));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 100));
		return painter;
	}

	private static TimeSeriesUnivariate series(List<Long> times, Double... values) {
		return new TimeSeriesUnivariate(new ArrayList<>(times), new ArrayList<>(Arrays.asList(values)));
	}

	private static BufferedImage render(ArrowValueUncertaintyRangePainter painter) {
		var image = new BufferedImage(130, 130, BufferedImage.TYPE_INT_ARGB);
		var graphics = image.createGraphics();
		graphics.setColor(Color.WHITE);
		graphics.fillRect(0, 0, 130, 130);
		painter.draw(graphics);
		graphics.dispose();
		return image;
	}
}
