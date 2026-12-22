package com.github.TKnudsen.infoVisTime.view.painters;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Shape;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunction;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.TimeSeriesUnivariateChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.TimeSeriesUnivariateCharts;
import com.github.TKnudsen.infoVisTime.view.tools.AreaFillPathTools;
import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * <p>
 * Exercises aggregation, missing-data gaps, selection overlays and viewport clipping without a display.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class TimeSeriesRenderingRegressionTest {

	private static class Painter extends TimeSeriesPainterWithPointSelection {
		Painter(TimeSeriesUnivariate data) { super(data); }
		List<Point2D> points() { return timeSeriesScreenData; }
		double[] range() { return new double[] { getYPositionEncodingFunction().getMinWorldValue().doubleValue(),
				getYPositionEncodingFunction().getMaxWorldValue().doubleValue() }; }
		void segments(Graphics2D graphics, List<Point2D> points, boolean path) {
			drawScreenPoints(graphics, points, Color.BLACK, new BasicStroke(1), path);
		}
	}

	@Test
	public void exactPixelBoundariesDoNotDropThePeak() {
		var points = List.<Point2D>of(point(0, 0), point(1, 100), point(2, 0));
		assertEquals(points, ViewTransformationTools.calculateScreenDataAggregation(points));
		var inPlace = new ArrayList<>(points);
		ViewTransformationTools.aggregateScreenData(inPlace);
		assertEquals(points, inPlace);
		var reversed = List.<Point2D>of(point(2, 0), point(1, 100), point(0, 0));
		assertEquals(reversed, ViewTransformationTools.calculateScreenDataAggregation(reversed));
	}

	@Test
	public void aggregationKeepsEndpointsEvenWithinOnePixelAndNeverSpansGaps() {
		var narrow = List.<Point2D>of(point(0, 1), point(0.2, 3), point(0.4, 5));
		var result = ViewTransformationTools.calculateScreenDataAggregation(narrow);
		assertEquals(List.of(narrow.getFirst(), narrow.getLast()), result);
		var gap = point(0.3, Double.NaN);
		var interrupted = List.<Point2D>of(point(0, 1), point(0.2, 3), gap, point(0.4, 5), point(0.6, 6));
		assertEquals(interrupted, ViewTransformationTools.calculateScreenDataAggregation(interrupted));
	}

	@Test
	public void aggregationSwitchInvalidatesTheCachedCurve() {
		var painter = new Painter(series(0d, 10d, 0d, 10d, 0d));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 0.5, 100));
		render(painter);
		assertTrue(painter.points().size() < 5);
		painter.setEnableVisualAggregationX(false);
		render(painter);
		assertEquals(5, painter.points().size());
		painter.setEnableVisualAggregationX(true);
		render(painter);
		assertTrue(painter.points().size() < 5);
	}

	@Test
	public void nullNaNInfinityAndSentinelsAreGapsAndDoNotAffectBounds() {
		var series = series(1d, null, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -999d, 3d);
		series.setMissingValueIndicator(-999d);
		var painter = new Painter(series);
		painter.setSelectedFunction(t -> true);
		painter.setEnableVisualAggregationX(false);
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 100));
		render(painter);
		assertArrayEquals(new double[] { 1, 3 }, painter.range(), 0);
		assertEquals(7, painter.points().size());
		for (int i = 1; i < 6; i++)
			assertFalse(ViewTransformationTools.isFinitePoint(painter.points().get(i)));
		assertEquals(List.of(0L, 6L), painter.getElementsInShape(new Rectangle2D.Double(0, 0, 130, 130)));
		new TimeSeriesUnivariateChart(series);
		TimeSeriesUnivariateCharts.create("missing data", series);
		new TimeSeriesBundleChart(List.of(series));
	}

	@Test
	public void allMissingDataUsesFiniteFallbackBoundsAndRemainsDrawable() {
		var painter = new Painter(series(null, Double.NaN, Double.POSITIVE_INFINITY));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 100));
		render(painter);
		assertArrayEquals(new double[] { 0, 1 }, painter.range(), 0);
		assertTrue(painter.getElementsInShape(new Rectangle2D.Double(0, 0, 130, 130)).isEmpty());
	}

	@Test
	public void lineDoesNotBridgeAnUnavailableObservation() {
		var painter = new Painter(series(0d, null, 10d));
		painter.setDrawNaN(false);
		painter.setPaint(Color.BLACK);
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 100));
		var image = render(painter);
		assertEquals(Color.WHITE.getRGB(), image.getRGB(60, 60));
	}

	@Test
	public void filledAreasRemainEmptyAcrossMissingIntervals() {
		var painter = new AreaChartPainter(series(5d, 5d, null, 5d, 5d), Color.RED);
		painter.setDrawNaN(false);
		painter.setYPositionEncodingFunction(new PositionEncodingFunction(0d, 10d, 10d, 110d, true));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 100));
		var image = render(painter);
		assertEquals(Color.RED.getRGB(), image.getRGB(20, 85));
		assertEquals(Color.WHITE.getRGB(), image.getRGB(60, 85));
		assertEquals(Color.RED.getRGB(), image.getRGB(100, 85));
		var gapPoints = List.<Point2D>of(point(10, 30), point(30, 30), point(60, Double.NaN), point(90, 30), point(110, 30));
		Shape area = AreaFillPathTools.createFillPath(gapPoints, new Rectangle2D.Double(10, 10, 100, 100));
		assertTrue(area.contains(20, 80));
		assertFalse(area.contains(60, 80));
		assertTrue(area.contains(100, 80));
	}

	@Test
	public void selectionRemainsVisibleOverThickLinesAndOpaqueFills() {
		var painter = new Painter(series(0d, 1d, 0d));
		painter.setYPositionEncodingFunction(new PositionEncodingFunction(0d, 2d, 10d, 110d, true));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 100));
		painter.setStroke(new BasicStroke(12));
		painter.setPaint(Color.BLACK);
		painter.setFillTimeSeries(true);
		painter.setFillPathColor(Color.BLACK);
		painter.setSelectionColor(Color.MAGENTA);
		painter.setSelectedFunction(t -> t == 1L);
		assertEquals(Color.MAGENTA.getRGB(), render(painter).getRGB(60, 60));
	}

	@Test
	public void gradientPaintsWorkForBothSelectionModesAndGraphicsStateIsPreserved() {
		var painter = new Painter(series(0d, 1d, 0d));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 100));
		Paint gradient = new GradientPaint(10, 10, Color.RED, 110, 110, Color.BLUE);
		painter.setPaint(gradient);
		painter.setSelectionColor(gradient);
		painter.setSelectedFunction(t -> true);
		for (boolean useSelectionColor : new boolean[] { true, false }) {
			painter.setUseSelectionColor(useSelectionColor);
			var graphics = new BufferedImage(130, 130, BufferedImage.TYPE_INT_ARGB).createGraphics();
			graphics.setPaint(gradient);
			var clip = new Rectangle2D.Double(5, 5, 115, 115);
			graphics.setClip(clip);
			var stroke = new BasicStroke(3);
			graphics.setStroke(stroke);
			painter.draw(graphics);
			assertSame(gradient, graphics.getPaint());
			assertEquals(clip, graphics.getClip().getBounds2D());
			assertSame(stroke, graphics.getStroke());
			graphics.dispose();
		}
	}

	@Test
	public void clippingPreservesTheOriginalSlopeInBothLineModes() {
		var painter = new Painter(series(0d, 1d));
		painter.setRectangle(new Rectangle2D.Double(10, 10, 100, 100));
		for (boolean path : new boolean[] { true, false }) {
			var image = blank();
			var graphics = image.createGraphics();
			painter.segments(graphics, List.of(point(-90, 10), point(110, 110)), path);
			assertEquals(Color.BLACK.getRGB(), image.getRGB(10, 60));
			assertEquals(Color.WHITE.getRGB(), image.getRGB(10, 10));
			assertEquals(Color.WHITE.getRGB(), image.getRGB(9, 59));
			graphics.dispose();
		}
	}

	@Test
	public void drawingBeforeLayoutIsHarmless() {
		render(new Painter(series(1d, 2d)));
	}

	private static Point2D point(double x, double y) { return new Point2D.Double(x, y); }

	private static TimeSeriesUnivariate series(Double... values) {
		List<Long> times = new ArrayList<>();
		for (int i = 0; i < values.length; i++) times.add((long) i);
		return new TimeSeriesUnivariate(times, new ArrayList<>(Arrays.asList(values)));
	}

	private static BufferedImage blank() {
		var image = new BufferedImage(130, 130, BufferedImage.TYPE_INT_ARGB);
		var graphics = image.createGraphics();
		graphics.setColor(Color.WHITE);
		graphics.fillRect(0, 0, 130, 130);
		graphics.dispose();
		return image;
	}

	private static BufferedImage render(TimeSeriesPainter painter) {
		var image = blank();
		var graphics = image.createGraphics();
		painter.draw(graphics);
		graphics.dispose();
		return image;
	}
}
