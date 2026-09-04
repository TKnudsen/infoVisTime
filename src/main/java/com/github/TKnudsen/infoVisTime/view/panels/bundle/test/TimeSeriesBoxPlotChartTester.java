package com.github.TKnudsen.infoVisTime.view.panels.bundle.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBoxPlotPainter;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBoxPlotChart;
import com.github.TKnudsen.timeseries.data.ITimeValuePair;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariateFactory;
import com.github.TKnudsen.timeseries.data.univariate.TimeValuePairUnivariate;

/**
 * Manual demo for {@link TimeSeriesBoxPlotChart}.
 *
 * @since 2026
 */
public class TimeSeriesBoxPlotChartTester {

	public static void main(String[] args) {
		// A plain random walk (the previous basis here) stays clamped to [0,100]
		// and, started from the same value across all 8 series, mostly drifts
		// together -- the per-bin distribution barely widens or narrows, so the
		// box plots along the chart look nearly identical/flat. Sine waves with a
		// different phase/amplitude per series (plus a slow shared trend and
		// noise) instead make the bundle's spread visibly breathe in and out over
		// time -- as the phases align the boxes narrow, as they diverge the boxes
		// widen -- which is the whole point of a box-plot-over-time chart.
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		int length = 300;
		for (int i = 0; i < 8; i++) {
			double phase = i * Math.PI / 4;
			double amplitude = 10 + i * 3;

			List<ITimeValuePair<Double>> points = new ArrayList<>();
			for (int t = 0; t < length; t++) {
				double trend = t * 0.05;
				double seasonal = amplitude * Math.sin(t * 0.05 + phase);
				double noise = (Math.random() - 0.5) * 6;
				points.add(new TimeValuePairUnivariate(t * 1000L, 50 + trend + seasonal + noise));
			}
			bundle.add(TimeSeriesUnivariateFactory.newTimeSeries(points));
		}

		TimeSeriesBoxPlotChart chart = new TimeSeriesBoxPlotChart(bundle);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesBoxPlotChart Tester", 1000, 400);

		// no mouse-driven pan/zoom built in -- attach it explicitly
		long xMin = TimeSeriesBoxPlotPainter.getFirstTimestampAcrossBundle(bundle);
		long xMax = TimeSeriesBoxPlotPainter.getLastTimestampAcrossBundle(bundle);

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				chart.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(chart);
		panningHandler.addNumberIntervalListener(chart);

		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, chart.getXPositionEncodingFunction());
		zoomingHandler.attachTo(chart);
		zoomingHandler.addNumberIntervalListener(chart);
	}
}
