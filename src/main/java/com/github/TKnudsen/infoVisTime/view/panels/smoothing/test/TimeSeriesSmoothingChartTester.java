package com.github.TKnudsen.infoVisTime.view.panels.smoothing.test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVisTime.view.panels.smoothing.TimeSeriesSmoothingChart;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesSmoothingChart}. Builds a noisy sine wave
 * and lets the chart smooth it via KDE (Gaussian kernel regression).
 *
 * @since 2026
 */
public class TimeSeriesSmoothingChartTester {

	public static void main(String[] args) {
		Random random = new Random(42);

		List<Long> timestamps = new ArrayList<>();
		List<Double> values = new ArrayList<>();

		for (long t = 0; t < 1000; t++) {
			double signal = Math.sin(t / 30.0) * 10;
			double noise = random.nextGaussian() * 3;

			timestamps.add(t);
			values.add(signal + noise);
		}

		ITimeSeriesUnivariate raw = new TimeSeriesUnivariate(timestamps, values);

		TimeSeriesSmoothingChart chart = new TimeSeriesSmoothingChart(raw, 10.0, Color.GRAY, Color.RED);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesSmoothingChart Tester", 1000, 400);
	}
}
