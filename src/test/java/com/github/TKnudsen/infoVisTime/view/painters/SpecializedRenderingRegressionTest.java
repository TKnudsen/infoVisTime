package com.github.TKnudsen.infoVisTime.view.painters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalPainter;
import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunction;
import com.github.TKnudsen.infoVis.view.visualChannels.position.x.IXPositionEncoding;
import com.github.TKnudsen.infoVisTime.view.painters.color.TimeSeriesColorOverTimePainter;
import com.github.TKnudsen.infoVisTime.view.painters.univariate.HorizonGraphPainter;
import com.github.TKnudsen.infoVisTime.view.painters.univariate.MirroredHorizonGraphPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.infoVisTime.view.panels.color.TimeSeriesColorOverTimeChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.AreaChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.HorizonGraphChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.LineChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.MirroredHorizonGraphChart;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * <p>
 * Verifies missing observations and shared time encodings in specialized charts.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class SpecializedRenderingRegressionTest {

	private static TimeSeriesUnivariate series(Double... values) {
		List<Long> times = new ArrayList<>();
		for (int i = 0; i < values.length; i++)
			times.add((long) i);
		return new TimeSeriesUnivariate(times, new ArrayList<>(Arrays.asList(values)));
	}

	@Test
	public void specializedChartsIgnoreMissingValuesWhenDeterminingBounds() {
		var data = series(1d, null, Double.NaN, Double.POSITIVE_INFINITY, -999d, 3d);
		data.setMissingValueIndicator(-999d);
		for (TimeSeriesChart chart : List.of(new LineChart(data), new AreaChart(data, Color.BLUE),
				new HorizonGraphChart(data), new MirroredHorizonGraphChart(data))) {
			assertEquals(1, chart.getYPositionEncodingFunction().getMinWorldValue().doubleValue(), 0);
			assertEquals(3, chart.getYPositionEncodingFunction().getMaxWorldValue().doubleValue(), 0);
		}
	}

	@Test
	public void defaultHorizonOriginPreservesTemporalWeightingAndHandlesMissingObservations() {
		var data = new TimeSeriesUnivariate(List.of(0L, 2L, 10L), List.of(0d, 4d, 10d));
		assertEquals(6, new HorizonGraphPainter(data).getOriginValue(), 0);
		assertEquals(6, new MirroredHorizonGraphPainter(data).getOriginValue(), 0);
		var missing = series(null, Double.NaN, Double.POSITIVE_INFINITY);
		assertTrue(Double.isFinite(new HorizonGraphPainter(missing).getOriginValue()));
		assertTrue(Double.isFinite(new MirroredHorizonGraphPainter(missing).getOriginValue()));
		assertEquals(1, new HorizonGraphPainter(series(1d)).getOriginValue(), 0);
	}

	@Test
	@SuppressWarnings("unchecked")
	public void horizonLayersKeepEachMissingTimestampAsAGap() throws Exception {
		var data = series(1d, null, Double.NaN, Double.NEGATIVE_INFINITY, -999d, 3d);
		data.setMissingValueIndicator(-999d);
		Field field = HorizonGraphPainter.class.getDeclaredField("layerScreenPoints");
		field.setAccessible(true);
		for (HorizonGraphPainter painter : List.of(new HorizonGraphPainter(data, 2, 3),
				new MirroredHorizonGraphPainter(data, 2, 3))) {
			painter.setRectangle(new Rectangle2D.Double(0, 0, 100, 100));
			var layers = (Map<Integer, List<Point2D>>) field.get(painter);
			assertEquals(6, layers.size());
			for (List<Point2D> points : layers.values()) {
				assertEquals(data.size(), points.size());
				assertTrue(Double.isFinite(points.getFirst().getY()));
				assertTrue(Double.isFinite(points.getLast().getY()));
				for (int i = 1; i < 5; i++)
					assertTrue(Double.isNaN(points.get(i).getY()));
			}
		}
	}

	@Test(expected = IllegalArgumentException.class)
	public void horizonRejectsNonFiniteExplicitOrigins() {
		new HorizonGraphPainter(series(1d, 3d), Double.NaN, 3);
	}

	@Test
	public void colorStripUsesTheChartsZoomedAndReplacedTimeAxis() {
		var chart = new TimeSeriesColorOverTimeChart(List.of(0L, 50L, 100L), t -> Color.RED);
		var painter = chart.getChartPainters(TimeSeriesColorOverTimePainter.class).getFirst();
		chart.setXAxisMaxValue(200L);
		assertMappedPixel(chart, painter, 50L);
		chart.setXAxisPainter(new XAxisNumericalPainter<Long>(-100L, 300L));
		assertMappedPixel(chart, painter, 50L);
	}

	private static void assertMappedPixel(TimeSeriesColorOverTimeChart chart,
			TimeSeriesColorOverTimePainter painter, long timestamp) {
		var mapping = chart.getXPositionEncodingFunction();
		mapping.setMinPixel(10d);
		mapping.setMaxPixel(210d);
		painter.setRectangle(new Rectangle2D.Double(0, 0, 240, 100));
		assertEquals(10, mapping.getMinPixel().doubleValue(), 0);
		assertEquals(210, mapping.getMaxPixel().doubleValue(), 0);
		BufferedImage image = new BufferedImage(250, 110, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try {
			painter.draw(graphics);
		} finally {
			graphics.dispose();
		}
		int x = mapping.apply(timestamp).intValue();
		assertEquals(Color.RED.getRGB(), image.getRGB(x, 20));
		assertEquals(0, image.getRGB(x + 2, 20));
	}

	@Test
	public void standaloneColorStripResizesAndExternalEncodingClipsAndPreservesGraphics() {
		var painter = new TimeSeriesColorOverTimePainter(List.of(0L, 50L, 100L), t -> Color.RED);
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 60));
		assertRedAt(painter, 60);
		painter.setRectangle(new Rectangle2D.Double(10, 10, 200, 60));
		assertRedAt(painter, 110);
		((IXPositionEncoding) painter).setXPositionEncodingFunction(
				new PositionEncodingFunction(40L, 60L, 10d, 110d));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 60));
		BufferedImage image = new BufferedImage(250, 100, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		var paint = new GradientPaint(0, 0, Color.BLUE, 100, 100, Color.GREEN);
		graphics.setPaint(paint);
		try {
			painter.draw(graphics);
			assertSame(paint, graphics.getPaint());
			assertEquals(Color.RED.getRGB(), image.getRGB(60, 20));
			assertEquals(0, image.getRGB(200, 20));
			assertFalse(graphics.getClip() != null);
		} finally {
			graphics.dispose();
		}
	}

	private static void assertRedAt(TimeSeriesColorOverTimePainter painter, int x) {
		BufferedImage image = new BufferedImage(250, 100, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try {
			painter.draw(graphics);
			assertEquals(Color.RED.getRGB(), image.getRGB(x, 20));
		} finally {
			graphics.dispose();
		}
	}
}
