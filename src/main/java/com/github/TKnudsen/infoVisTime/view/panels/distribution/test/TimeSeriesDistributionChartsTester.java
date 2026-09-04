package com.github.TKnudsen.infoVisTime.view.panels.distribution.test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.panels.distribution1D.KernelDensityChart;
import com.github.TKnudsen.infoVisTime.view.panels.distribution.TimeSeriesDistributionCharts;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesDistributionCharts}. Builds a
 * non-equidistantly-sampled time series -- densely sampled around a low
 * value, sparsely sampled around a high value -- to show that the duration
 * weighting keeps the value distribution honest instead of over-representing
 * the densely-sampled stretch just because it has more observations.
 *
 * @since 2026
 */
public class TimeSeriesDistributionChartsTester {

	public static void main(String[] args) {
		Random random = new Random(42);

		List<Long> timestamps = new ArrayList<>();
		List<Double> values = new ArrayList<>();

		// densely sampled (every ~1 unit) around value 0.2, for a while
		long t = 0;
		for (int i = 0; i < 500; i++) {
			timestamps.add(t);
			values.add(0.2 + random.nextGaussian() * 0.03);
			t += 1;
		}

		// sparsely sampled (every ~50 units) around value 0.8, for the same total
		// duration -- an unweighted density estimate would still show the 0.2 bump
		// as far more "common" purely because it has 50x more data points
		for (int i = 0; i < 10; i++) {
			timestamps.add(t);
			values.add(0.8 + random.nextGaussian() * 0.03);
			t += 50;
		}

		ITimeSeriesUnivariate timeSeries = new TimeSeriesUnivariate(timestamps, values);

		KernelDensityChart chart = TimeSeriesDistributionCharts.createValueDistributionChart(timeSeries, 0.0, 1.0,
				500, 0.02, Color.CYAN);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesDistributionCharts Tester", 1000, 400);
	}
}
