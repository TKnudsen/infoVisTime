package com.github.TKnudsen.infoVisTime.view.panels.univariate.test;

import java.awt.Color;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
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
	}
}
