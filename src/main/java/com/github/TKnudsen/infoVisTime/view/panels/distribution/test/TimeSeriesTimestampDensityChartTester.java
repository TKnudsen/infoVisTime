package com.github.TKnudsen.infoVisTime.view.panels.distribution.test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVisTime.view.panels.distribution.TimeSeriesTimestampDensityChart;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimestampDensityCalculator;

/**
 * Manual demo for {@link TimeSeriesTimestampDensityChart}. Builds the same
 * densely-then-sparsely-sampled time series as {@code
 * TimeSeriesDistributionChartsTester}, but this time visualizes the sampling
 * density itself over time -- a spike early on (dense sampling), tapering
 * off later (sparse sampling).
 *
 * @since 2026
 */
public class TimeSeriesTimestampDensityChartTester {

	public static void main(String[] args) {
		Random random = new Random(42);

		List<Long> timestamps = new ArrayList<>();
		List<Double> values = new ArrayList<>();

		long t = 0;
		for (int i = 0; i < 500; i++) {
			timestamps.add(t);
			values.add(0.2 + random.nextGaussian() * 0.03);
			t += 1;
		}

		for (int i = 0; i < 10; i++) {
			timestamps.add(t);
			values.add(0.8 + random.nextGaussian() * 0.03);
			t += 50;
		}

		ITimeSeriesUnivariate timeSeries = new TimeSeriesUnivariate(timestamps, values);

		long minTime = timeSeries.getFirstTimestamp();
		long maxTime = timeSeries.getLastTimestamp();

		List<Long> evaluationTimestamps = TimestampDensityCalculator.createEvaluationGrid(minTime, maxTime, 500);
		TimestampDensityCalculator calculator = new TimestampDensityCalculator(20.0);
		List<Double> density = calculator.estimateTimestampDensity(timeSeries, evaluationTimestamps);

		TimeSeriesTimestampDensityChart chart = new TimeSeriesTimestampDensityChart(evaluationTimestamps, density,
				Color.ORANGE);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesTimestampDensityChart Tester", 1000, 400);
	}
}
