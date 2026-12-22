package com.github.TKnudsen.infoVisTime.view.panels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.ComponentEvent;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import javax.swing.SwingUtilities;

import org.junit.Test;

import com.github.TKnudsen.ComplexDataObject.data.interval.NumberInterval;
import com.github.TKnudsen.infoVis.view.interaction.event.NumberIntervalChangedEvent;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainterWithPointSelection;
import com.github.TKnudsen.infoVisTime.view.painters.color.TimeSeriesColorOverTimePainter;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleChartWithPointSelection;
import com.github.TKnudsen.infoVisTime.view.panels.color.TimeSeriesColorOverTimeChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.AreaChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.HorizonGraphChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.MirroredHorizonGraphChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.TimeSeriesUnivariateChart;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * <p>
 * Exercises linked time-axis interactions and resize sequences on the Swing event thread.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class TimeSeriesChartInteractionTest {

	private static TimeSeriesUnivariate data() {
		return new TimeSeriesUnivariate(List.of(0L, 250L, 500L, 750L, 1000L), List.of(0d, 2d, 4d, 2d, 0d));
	}

	@Test
	public void wheelZoomUpdatesTheCurveAndHitTesting() throws Exception {
		onEdt(() -> {
			var chart = new TimeSeriesUnivariateChart(data());
			resize(chart, 600, 300);
			Point oldPoint = point(chart, 250, 2);
			var zoom = zoom(chart);
			try {
				wheel(chart, point(chart, 500, 4).x, -1, 1000);
				assertDomain(chart, 150, 850);
				render(chart);
				assertTrue(chart.getElementsAtPoint(point(chart, 250, 2)).contains(250L));
				assertFalse(chart.getElementsAtPoint(oldPoint).contains(250L));
			} finally {
				zoom.attachTo(null);
			}
		});
	}

	@Test
	public void offCenterZoomAndDoubleClickResetKeepDifferentSizedChartsSynchronized() throws Exception {
		onEdt(() -> {
			var first = new TimeSeriesUnivariateChart(data());
			var second = new TimeSeriesUnivariateChart(data());
			resize(first, 500, 240);
			resize(second, 900, 400);
			var zoom = zoom(first);
			zoom.addNumberIntervalListener(second);
			try {
				int cursor = point(first, 250, 2).x;
				double anchor = first.getXPositionEncodingFunction().inverseMapping((double) cursor).doubleValue();
				wheel(first, cursor, -1, 1000);
				assertEquals(anchor, first.getXPositionEncodingFunction().inverseMapping((double) cursor).doubleValue(), 2);
				assertDomain(second, min(first), max(first));
				assertTrue(max(first) - min(first) < 1000);
				MouseEvent reset = new MouseEvent(first, MouseEvent.MOUSE_RELEASED, 2000, 0,
						cursor, 50, 2, false, MouseEvent.BUTTON1);
				for (var listener : first.getMouseListeners())
					listener.mouseReleased(reset);
				assertDomain(first, 0, 1000);
				assertDomain(second, 0, 1000);
			} finally {
				zoom.attachTo(null);
			}
		});
	}

	@Test
	public void draggingPansTheCurveAndLinkedColorStrip() throws Exception {
		onEdt(() -> {
			var chart = new TimeSeriesUnivariateChart(data());
			var strip = new TimeSeriesColorOverTimeChart(List.of(0L, 500L, 1000L), t -> Color.RED);
			resize(chart, 600, 300);
			resize(strip, 600, 150);
			interval(chart, 200, 800);
			interval(strip, 200, 800);
			var pan = new PanningOneAxisHandler(0L, 1000L, chart.getXPositionEncodingFunction());
			pan.addNumberIntervalListener(chart);
			pan.addNumberIntervalListener(strip);
			pan.attachTo(chart);
			try {
				Point original = point(chart, 500, 4);
				drag(chart, original.x, original.x + 40);
				assertTrue(min(chart) < 200);
				assertEquals(600, max(chart) - min(chart), 0);
				assertEquals(original.x + 40, point(chart, 500, 4).x, 2);
				assertDomain(strip, min(chart), max(chart));
				assertTrue(chart.getElementsAtPoint(point(chart, 500, 4)).contains(500L));
				assertStripAtMappedTime(strip, 500);
			} finally {
				pan.attachTo(null);
			}
		});
	}

	@Test
	public void zoomUsesTheNewPixelRangeAfterResizing() throws Exception {
		onEdt(() -> {
			var chart = new TimeSeriesUnivariateChart(data());
			resize(chart, 400, 240);
			var zoom = zoom(chart);
			try {
				resize(chart, 1000, 500);
				int cursor = point(chart, 750, 2).x;
				double anchor = chart.getXPositionEncodingFunction().inverseMapping((double) cursor).doubleValue();
				wheel(chart, cursor, -1, 1000);
				assertEquals(anchor, chart.getXPositionEncodingFunction().inverseMapping((double) cursor).doubleValue(), 2);
				assertTrue(chart.getElementsAtPoint(point(chart, 750, 2)).contains(750L));
			} finally {
				zoom.attachTo(null);
			}
		});
	}

	@Test
	public void growShrinkAndRestorePreserveDomainsAndSelectedTimestamp() throws Exception {
		onEdt(() -> {
			var chart = new TimeSeriesUnivariateChart(data());
			chart.setSelectedFunction(timestamp -> timestamp == 500L);
			var painter = chart.getChartPainters(TimeSeriesPainterWithPointSelection.class).getFirst();
			painter.setSelectionColor(Color.MAGENTA);
			for (int[] size : new int[][] { { 600, 300 }, { 1200, 600 }, { 160, 100 }, { 600, 300 } }) {
				BufferedImage image = resize(chart, size[0], size[1]);
				assertDomain(chart, 0, 1000);
				Point selected = point(chart, 500, 4);
				assertTrue(chart.getElementsAtPoint(selected).contains(500L));
				assertColorNear(image, selected, Color.MAGENTA);
				assertEquals(painter.getChartRectangle().getMinX(),
						chart.getXPositionEncodingFunction().getMinPixel().doubleValue(), 0);
				assertEquals(painter.getChartRectangle().getMaxX(),
						chart.getXPositionEncodingFunction().getMaxPixel().doubleValue(), 0);
			}
		});
	}

	@Test
	public void bundleSelectionAndPerSeriesPaintSurviveResizingWhileZoomed() throws Exception {
		onEdt(() -> {
			var first = data();
			var second = new TimeSeriesUnivariate(List.of(0L, 500L, 1000L), List.of(4d, 0d, 4d));
			var chart = new TimeSeriesBundleChartWithPointSelection(List.of(first, second));
			chart.setPaint(first, Color.RED);
			chart.setPaint(second, Color.BLUE);
			interval(chart, 200, 800);
			for (int[] size : new int[][] { { 300, 200 }, { 1000, 500 }, { 300, 200 } }) {
				resize(chart, size[0], size[1]);
				assertDomain(chart, 200, 800);
				assertTrue(chart.getElementsAtPoint(point(chart, 250, 2)).contains(250L));
				var painters = chart.getChartPainters(TimeSeriesPainterWithPointSelection.class);
				assertEquals(Color.RED, painters.get(0).getPaint());
				assertEquals(Color.BLUE, painters.get(1).getPaint());
			}
		});
	}

	@Test
	public void colorStripRemainsAlignedAcrossResizeAndPanSequences() throws Exception {
		onEdt(() -> {
			var chart = new TimeSeriesColorOverTimeChart(List.of(0L, 500L, 1000L), t -> Color.RED);
			for (int[] size : new int[][] { { 300, 120 }, { 1000, 220 }, { 300, 120 } }) {
				resize(chart, size[0], size[1]);
				interval(chart, 100, 900);
				assertStripAtMappedTime(chart, 500);
				interval(chart, 200, 1000);
				assertStripAtMappedTime(chart, 500);
			}
		});
	}

	@Test
	public void areaAndHorizonChartsMatchFreshChartsAfterResizeCycles() throws Exception {
		onEdt(() -> {
			for (int kind = 0; kind < 3; kind++) {
				TimeSeriesChart chart = specialized(kind);
				resize(chart, 350, 180);
				resize(chart, 900, 420);
				BufferedImage actual = resize(chart, 350, 180);
				BufferedImage expected = resize(specialized(kind), 350, 180);
				assertImagesEqual(expected, actual);
			}
		});
	}

	@Test
	public void collapsedChartRecoversItsGeometryOnExpansion() throws Exception {
		onEdt(() -> {
			var chart = new TimeSeriesUnivariateChart(data());
			resize(chart, 600, 300);
			chart.setSize(0, 0);
			chart.dispatchEvent(new ComponentEvent(chart, ComponentEvent.COMPONENT_RESIZED));
			BufferedImage actual = resize(chart, 600, 300);
			assertImagesEqual(resize(new TimeSeriesUnivariateChart(data()), 600, 300), actual);
		});
	}

	private static TimeSeriesChart specialized(int kind) {
		return switch (kind) {
		case 0 -> new AreaChart(data(), Color.CYAN);
		case 1 -> new HorizonGraphChart(data(), 2, 3);
		default -> new MirroredHorizonGraphChart(data(), 2, 3);
		};
	}

	private static ZoomingHandler zoom(TimeSeriesChart chart) {
		var handler = new ZoomingHandler(0L, 1000L, chart.getXPositionEncodingFunction());
		handler.addNumberIntervalListener(chart);
		handler.attachTo(chart);
		return handler;
	}

	private static void wheel(TimeSeriesChart chart, int x, int rotation, long when) {
		var event = new MouseWheelEvent(chart, MouseEvent.MOUSE_WHEEL, when, 0, x, 60, 0, false,
				MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, rotation);
		for (var listener : chart.getMouseWheelListeners())
			listener.mouseWheelMoved(event);
	}

	private static void drag(TimeSeriesChart chart, int from, int to) {
		var press = new MouseEvent(chart, MouseEvent.MOUSE_PRESSED, 1000, InputEvent.BUTTON1_DOWN_MASK,
				from, 60, 1, false, MouseEvent.BUTTON1);
		for (var listener : chart.getMouseListeners())
			listener.mousePressed(press);
		var drag = new MouseEvent(chart, MouseEvent.MOUSE_DRAGGED, 2000, InputEvent.BUTTON1_DOWN_MASK,
				to, 60, 0, false, MouseEvent.NOBUTTON);
		for (var listener : chart.getMouseMotionListeners())
			listener.mouseDragged(drag);
		var release = new MouseEvent(chart, MouseEvent.MOUSE_RELEASED, 3000, 0, to, 60, 1, false,
				MouseEvent.BUTTON1);
		for (var listener : chart.getMouseListeners())
			listener.mouseReleased(release);
	}

	private static void interval(TimeSeriesChart chart, long min, long max) {
		chart.numberIntervalChanged(new NumberIntervalChangedEvent(chart, null, new NumberInterval(min, max)));
	}

	private static double min(TimeSeriesChart chart) {
		return chart.getXPositionEncodingFunction().getMinWorldValue().doubleValue();
	}

	private static double max(TimeSeriesChart chart) {
		return chart.getXPositionEncodingFunction().getMaxWorldValue().doubleValue();
	}

	private static void assertDomain(TimeSeriesChart chart, double min, double max) {
		assertEquals(min, min(chart), 1);
		assertEquals(max, max(chart), 1);
	}

	private static Point point(TimeSeriesChart chart, long timestamp, double value) {
		return new Point((int) Math.round(chart.getXPositionEncodingFunction().apply(timestamp)),
				(int) Math.round(chart.getYPositionEncodingFunction().apply(value)));
	}

	private static BufferedImage resize(TimeSeriesChart chart, int width, int height) {
		chart.setSize(width, height);
		chart.dispatchEvent(new ComponentEvent(chart, ComponentEvent.COMPONENT_RESIZED));
		return render(chart);
	}

	private static BufferedImage render(TimeSeriesChart chart) {
		var image = new BufferedImage(chart.getWidth(), chart.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try {
			chart.paint(graphics);
		} finally {
			graphics.dispose();
		}
		return image;
	}

	private static void assertStripAtMappedTime(TimeSeriesColorOverTimeChart chart, long timestamp) {
		var painter = chart.getChartPainters(TimeSeriesColorOverTimePainter.class).getFirst();
		var location = new Point((int) Math.round(chart.getXPositionEncodingFunction().apply(timestamp)),
				(int) painter.getChartRectangle().getCenterY());
		assertColorNear(render(chart), location, Color.RED);
	}

	private static void assertColorNear(BufferedImage image, Point point, Color color) {
		for (int dx = -2; dx <= 2; dx++)
			for (int dy = -2; dy <= 2; dy++) {
				int x = point.x + dx;
				int y = point.y + dy;
				if (x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()
						&& image.getRGB(x, y) == color.getRGB())
					return;
			}
		throw new AssertionError("Expected " + color + " at " + point);
	}

	private static void assertImagesEqual(BufferedImage expected, BufferedImage actual) {
		assertEquals(expected.getWidth(), actual.getWidth());
		assertEquals(expected.getHeight(), actual.getHeight());
		for (int y = 0; y < expected.getHeight(); y++)
			for (int x = 0; x < expected.getWidth(); x++)
				assertEquals("Pixel at " + x + ", " + y, expected.getRGB(x, y), actual.getRGB(x, y));
	}

	private static void onEdt(Runnable action) throws Exception {
		try {
			SwingUtilities.invokeAndWait(action);
		} catch (InvocationTargetException ex) {
			if (ex.getCause() instanceof Error error)
				throw error;
			if (ex.getCause() instanceof Exception exception)
				throw exception;
			throw ex;
		}
	}
}
