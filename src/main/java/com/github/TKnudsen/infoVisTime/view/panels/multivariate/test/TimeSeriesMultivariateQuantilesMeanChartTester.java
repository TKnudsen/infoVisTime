package com.github.TKnudsen.infoVisTime.view.panels.multivariate.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVisTime.view.panels.multivariate.TimeSeriesMultivariateQuantilesMeanChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesMultivariateQuantilesMeanChart}.
 *
 * @since 2026
 */
public class TimeSeriesMultivariateQuantilesMeanChartTester {

	public static void main(String[] args) {
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		for (int i = 0; i < 7; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));

		TimeSeriesMultivariateQuantilesMeanChart chart = new TimeSeriesMultivariateQuantilesMeanChart(null, bundle,
				0.1);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesMultivariateQuantilesMeanChart Tester", 1000, 400);
	}
}
