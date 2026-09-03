package com.github.TKnudsen.infoVisTime.view.panels.univariate.test;

import java.awt.Color;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.AreaChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link AreaChart}.
 *
 * @since 2026
 */
public class AreaChartTester {

	public static void main(String[] args) {
		ITimeSeriesUnivariate timeSeries = TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0,
				300);

		AreaChart chart = new AreaChart(timeSeries, Color.CYAN);

		SVGFrameTools.dropSVGFrame(chart, "AreaChart Tester", 1000, 400);

		// AreaChart has no mouse-driven pan/zoom built in -- it has to be attached
		// explicitly, same as every other chart in this library
		long xMin = timeSeries.getFirstTimestamp();
		long xMax = timeSeries.getLastTimestamp();

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				chart.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(chart);
		panningHandler.addNumberIntervalListener(chart);

		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, chart.getXPositionEncodingFunction());
		zoomingHandler.attachTo(chart);
		zoomingHandler.addNumberIntervalListener(chart);
	}
}
