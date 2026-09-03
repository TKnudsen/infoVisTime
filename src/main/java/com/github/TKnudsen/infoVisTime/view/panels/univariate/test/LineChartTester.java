package com.github.TKnudsen.infoVisTime.view.panels.univariate.test;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.LineChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link LineChart}.
 *
 * @since 2026
 */
public class LineChartTester {

	public static void main(String[] args) {
		ITimeSeriesUnivariate timeSeries = TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0,
				300);

		LineChart chart = new LineChart(timeSeries);

		SVGFrameTools.dropSVGFrame(chart, "LineChart Tester", 1000, 400);

		// LineChart has no mouse-driven pan/zoom built in -- attach it explicitly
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
