package com.github.TKnudsen.infoVisTime.view.panels.uncertainty.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.panels.uncertainty.LineChartValueUncertaintyRangeChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * Manual demo for {@link LineChartValueUncertaintyRangeChart}.
 *
 * @since 2026
 */
public class LineChartValueUncertaintyRangeChartTester {

	public static void main(String[] args) {
		ITimeSeriesUnivariate timeSeries = TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0,
				60);

		List<Long> timestamps = timeSeries.getTimestamps();
		List<Double> lowerValues = new ArrayList<>();
		List<Double> upperValues = new ArrayList<>();
		for (Long t : timestamps) {
			double v = timeSeries.getValue(t, false);
			lowerValues.add(v - Math.random() * 5);
			upperValues.add(v + Math.random() * 5);
		}

		ITimeSeriesUnivariate lowerBound = new TimeSeriesUnivariate(timestamps, lowerValues);
		ITimeSeriesUnivariate upperBound = new TimeSeriesUnivariate(timestamps, upperValues);

		LineChartValueUncertaintyRangeChart chart = new LineChartValueUncertaintyRangeChart(timeSeries, lowerBound,
				upperBound);

		SVGFrameTools.dropSVGFrame(chart, "LineChartValueUncertaintyRangeChart Tester", 1000, 400);

		// no mouse-driven pan/zoom built in -- attach it explicitly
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
