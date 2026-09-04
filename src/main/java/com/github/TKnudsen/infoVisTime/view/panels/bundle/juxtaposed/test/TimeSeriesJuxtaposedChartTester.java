package com.github.TKnudsen.infoVisTime.view.panels.bundle.juxtaposed.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.juxtaposed.TimeSeriesJuxtaposedChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesJuxtaposedChart}.
 *
 * @since 2026
 */
public class TimeSeriesJuxtaposedChartTester {

	public static void main(String[] args) {
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		int bundleSize = 6;
		for (int i = 0; i < bundleSize; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(150.0));

		TimeSeriesJuxtaposedChart chart = new TimeSeriesJuxtaposedChart(bundle);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesJuxtaposedChart", 900, 600);
	}
}
