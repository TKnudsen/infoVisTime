package com.github.TKnudsen.infoVisTime.view.painters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Stroke;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundleMultipleQuantilesMeanPainter;
import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundlePainter;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleChart;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleChartWithSeriesSelection;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.multivariate.TimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * <p>
 * Keeps independent and mutable series associated with their own painters and styles.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class BundleIdentityRegressionTest {

	private static TimeSeriesUnivariate series(double offset) {
		return new TimeSeriesUnivariate(List.of(0L, 1L, 2L),
				new ArrayList<>(List.of(offset, offset + 1, offset + 2)));
	}

	private static class Chart extends TimeSeriesBundleChart {
		Chart(List<ITimeSeriesUnivariate> data) { super(data); }
		int tracked() { return timeSeriesViewTransformation.size(); }
		Paint paint(ITimeSeriesUnivariate series) { return timeSeriesViewTransformation.get(series).getPaint(); }
	}

	private static class Bundle extends TimeSeriesBundlePainter {
		Bundle(List<ITimeSeriesUnivariate> data) { super(null, data); }
		int points() { return timeSeriesBundlePoints.size(); }
		int styles() { return timeSeriesBundleShapeAttributes.size(); }
	}

	private static class Multi extends TimeSeriesBundleMultipleQuantilesMeanPainter {
		final List<Paint> drawn = new ArrayList<>();
		final List<Stroke> strokes = new ArrayList<>();
		Multi(List<ITimeSeriesMultivariate> data) { super(null, data, List.of(Color.RED, Color.BLUE), 0.1); }
		@Override
		protected void drawScreenPoints(Graphics2D graphics, List<Point2D> points, Paint paint, Stroke stroke,
				boolean path) {
			drawn.add(paint);
			strokes.add(stroke);
			super.drawScreenPoints(graphics, points, paint, stroke, path);
		}
	}

	@Test
	public void equalSeriesRetainIndependentPaintersAndStylesAfterMutation() {
		var first = series(1);
		var second = series(1);
		assertEquals(first, second);
		var chart = new Chart(List.of(first, second));
		assertEquals(2, chart.tracked());
		assertTrue(chart.setPaint(first, Color.RED));
		assertTrue(chart.setPaint(second, Color.BLUE));
		assertEquals(Color.RED, chart.paint(first));
		assertEquals(Color.BLUE, chart.paint(second));
		first.replaceValue(1, 9d);
		assertTrue(chart.setPaint(first, Color.GREEN));
		assertEquals(Color.GREEN, chart.paint(first));
		assertEquals(Color.BLUE, chart.paint(second));
	}

	@Test
	public void bundleCachesRetainEqualSeriesAndSurviveValueMutation() {
		var first = series(1);
		var second = series(1);
		var painter = new Bundle(List.of(first, second));
		painter.setRectangle(new Rectangle2D.Double(0, 0, 100, 100));
		assertEquals(2, painter.points());
		assertEquals(2, painter.styles());
		first.replaceValue(1, 9d);
		painter.setRectangle(new Rectangle2D.Double(0, 0, 200, 100));
		assertEquals(2, painter.points());
	}

	@Test
	public void selectionReturnsBothIndependentSeriesWithEqualValues() {
		var first = series(1);
		var second = series(1);
		var chart = new TimeSeriesBundleChartWithSeriesSelection(List.of(first, second));
		chart.setSize(400, 300);
		BufferedImage image = new BufferedImage(400, 300, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try {
			chart.paint(graphics);
		} finally {
			graphics.dispose();
		}
		var rectangle = new Rectangle2D.Double(0, 0, 400, 300);
		assertEquals(2, chart.getElementsInRectangle(rectangle).size());
		assertEquals(2, chart.getElementsInShape(rectangle).size());
	}

	@Test
	public void hidingBordersKeepsEveryBundleMeanAndItsColor() {
		var first = new TimeSeriesMultivariate(List.<ITimeSeriesUnivariate>of(series(1), series(3)));
		var second = new TimeSeriesMultivariate(List.<ITimeSeriesUnivariate>of(series(6), series(8)));
		var painter = new Multi(List.of(first, second));
		painter.setRectangle(new Rectangle2D.Double(0, 0, 200, 100));
		painter.setShowBorderLines(false);
		render(painter);
		assertEquals(List.of(Color.RED, Color.BLUE), painter.drawn);
		painter.drawn.clear();
		painter.setShowBorderLines(true);
		render(painter);
		assertEquals(List.of(Color.RED, Color.RED, Color.RED, Color.BLUE, Color.BLUE, Color.BLUE), painter.drawn);
	}

	@Test
	public void equalQuantileCurvesKeepMeanAndBorderStrokesDistinct() {
		var group = new TimeSeriesMultivariate(List.<ITimeSeriesUnivariate>of(series(1), series(1)));
		var painter = new Multi(List.of(group, group));
		painter.setRectangle(new Rectangle2D.Double(0, 0, 200, 100));
		render(painter);
		assertEquals(6, painter.drawn.size());
		assertTrue(!painter.strokes.get(0).equals(painter.strokes.get(1)));
		assertEquals(painter.strokes.get(0), painter.strokes.get(2));
	}

	private static void render(Multi painter) {
		Graphics2D graphics = new BufferedImage(210, 110, BufferedImage.TYPE_INT_ARGB).createGraphics();
		try {
			painter.draw(graphics);
		} finally {
			graphics.dispose();
		}
	}
}
