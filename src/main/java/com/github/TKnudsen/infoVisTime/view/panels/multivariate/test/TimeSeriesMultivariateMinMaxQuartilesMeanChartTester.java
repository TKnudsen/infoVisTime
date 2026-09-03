package com.github.TKnudsen.infoVisTime.view.panels.multivariate.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVisTime.view.panels.multivariate.TimeSeriesMultivariateMinMaxQuartilesMeanChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesMultivariateMinMaxQuartilesMeanChart}.
 *
 * @since 2026
 */
public class TimeSeriesMultivariateMinMaxQuartilesMeanChartTester {

	public static void main(String[] args) {
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		for (int i = 0; i < 7; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));

		TimeSeriesMultivariateMinMaxQuartilesMeanChart chart = new TimeSeriesMultivariateMinMaxQuartilesMeanChart(
				bundle);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesMultivariateMinMaxQuartilesMeanChart Tester", 1000, 400);
	}
}
