package com.github.TKnudsen.infoVisTime.view.panels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import org.junit.Test;

import com.github.TKnudsen.infoVis.view.ui.themes.VisualizationTheme;
import com.github.TKnudsen.infoVis.view.ui.themes.VisualizationThemeUtils;
import com.github.TKnudsen.infoVis.view.ui.themes.VisualizationThemes;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainterWithPointSelection;
import com.github.TKnudsen.infoVisTime.view.panels.color.TimeSeriesColorOverTimeChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.TimeSeriesUnivariateChart;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * <p>
 * Tests explicit theme application and look-and-feel defaults without creating application windows.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class TimeSeriesChartThemeTest {

	private static class Chart extends TimeSeriesUnivariateChart {
		private static final long serialVersionUID = 1L;
		Chart() {
			super(new TimeSeriesUnivariate(List.of(0L, 500L, 1000L), List.of(0d, 2d, 0d)));
		}

		void assertAxisColors(Color color) {
			assertAxisFontColors(color);
			assertEquals(color, xAxisPainter.getPaint());
			assertEquals(color, yAxisPainter.getPaint());
		}

		void assertAxisFontColors(Color color) {
			assertEquals(color, xAxisPainter.getFontColor());
			assertEquals(color, yAxisPainter.getFontColor());
		}
	}

	@Test
	public void lightDarkAndLightAgainUpdateAxesAndPreserveDataAndSelectionColors() throws Exception {
		onEdt(() -> {
			var chart = new Chart();
			chart.setPaint(Color.ORANGE);
			chart.setSelectedFunction(timestamp -> timestamp == 500L);
			var painter = chart.getChartPainters(TimeSeriesPainterWithPointSelection.class).getFirst();
			painter.setSelectionColor(Color.MAGENTA);
			for (VisualizationTheme theme : List.of(VisualizationThemes.classic(), VisualizationThemes.dark(),
					VisualizationThemes.classic())) {
				apply(chart, theme);
				chart.setSize(600, 300);
				chart.dispatchEvent(new ComponentEvent(chart, ComponentEvent.COMPONENT_RESIZED));
				BufferedImage image = render(chart);
				chart.assertAxisColors(theme.getFontColor());
				assertEquals(theme.getBackgroundColor(), chart.getBackground());
				assertEquals(Color.ORANGE, painter.getPaint());
				assertEquals(Color.MAGENTA, painter.getSelectionColor());
				Point selected = new Point((int) Math.round(chart.getXPositionEncodingFunction().apply(500L)),
						(int) Math.round(chart.getYPositionEncodingFunction().apply(2d)));
				assertTrue(chart.getElementsAtPoint(selected).contains(500L));
				assertTrue("Selection must remain visible after a theme switch", containsColor(image, Color.MAGENTA));
			}
		});
	}

	@Test
	public void themeSwitchAndResizeLeaveTheZoomedDomainAndCoordinatesConsistent() throws Exception {
		onEdt(() -> {
			var chart = new Chart();
			chart.setXAxisMinValue(100L);
			chart.setXAxisMaxValue(900L);
			chart.setSize(400, 240);
			chart.dispatchEvent(new ComponentEvent(chart, ComponentEvent.COMPONENT_RESIZED));
			double before = chart.getXPositionEncodingFunction().apply(500L);
			apply(chart, VisualizationThemes.dark());
			render(chart);
			assertEquals(before, chart.getXPositionEncodingFunction().apply(500L), 0);
			chart.setSize(900, 440);
			chart.dispatchEvent(new ComponentEvent(chart, ComponentEvent.COMPONENT_RESIZED));
			render(chart);
			assertEquals(100, chart.getXPositionEncodingFunction().getMinWorldValue().longValue());
			assertEquals(900, chart.getXPositionEncodingFunction().getMaxWorldValue().longValue());
			assertTrue(chart.getXPositionEncodingFunction().apply(500L) > before);
			chart.assertAxisColors(VisualizationThemes.dark().getFontColor());
		});
	}

	@Test
	public void themeApplicationDoesNotOverwriteCategoricalStripColors() throws Exception {
		onEdt(() -> {
			var chart = new TimeSeriesColorOverTimeChart(List.of(0L, 500L, 1000L),
					timestamp -> timestamp == 500L ? Color.GREEN : Color.ORANGE);
			chart.setSize(600, 250);
			chart.dispatchEvent(new ComponentEvent(chart, ComponentEvent.COMPONENT_RESIZED));
			for (VisualizationTheme theme : List.of(VisualizationThemes.dark(), VisualizationThemes.classic())) {
				apply(chart, theme);
				BufferedImage image = render(chart);
				assertTrue(containsColor(image, Color.GREEN));
				assertTrue(containsColor(image, Color.ORANGE));
			}
		});
	}

	@Test
	public void chartsCreatedAfterLookAndFeelDefaultChangesUseTheNewForeground() throws Exception {
		onEdt(() -> {
			Object oldForeground = UIManager.getDefaults().get("Label.foreground");
			try {
				for (Color foreground : List.of(Color.WHITE, Color.BLACK)) {
					UIManager.put("Label.foreground", foreground);
					var chart = new Chart();
					assertEquals(foreground, chart.getChartPainters(TimeSeriesPainterWithPointSelection.class).getFirst().getPaint());
					chart.assertAxisFontColors(foreground);
				}
			} finally {
				UIManager.put("Label.foreground", oldForeground);
			}
		});
	}

	private static void apply(TimeSeriesChart chart, VisualizationTheme theme) {
		VisualizationThemeUtils.applyThemeRecursively(chart, theme, true);
		chart.setAxisPaintersColor(theme.getFontColor());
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

	private static boolean containsColor(BufferedImage image, Color color) {
		for (int y = 0; y < image.getHeight(); y++)
			for (int x = 0; x < image.getWidth(); x++)
				if (image.getRGB(x, y) == color.getRGB())
					return true;
		return false;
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
