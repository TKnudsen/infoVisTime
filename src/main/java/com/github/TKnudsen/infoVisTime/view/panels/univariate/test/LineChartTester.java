package com.github.TKnudsen.infoVisTime.view.panels.univariate.test;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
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
	}
}
