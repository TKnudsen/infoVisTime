package com.github.TKnudsen.infoVisTime.view.panels.multivariate.test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.tools.ColorTools;
import com.github.TKnudsen.infoVisTime.view.panels.multivariate.StackedAreaChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link StackedAreaChart}.
 *
 * @since 2026
 */
public class StackedAreaChartTester {

	public static void main(String[] args) {
		int bundleSize = 4;

		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		List<Color> colors = new ArrayList<>();
		for (int i = 0; i < bundleSize; i++) {
			ITimeSeriesUnivariate timeSeries = TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(
					150.0, 300);
			clampToNonNegative(timeSeries);
			bundle.add(timeSeries);
			colors.add(ColorTools.randomColor());
		}

		StackedAreaChart chart = new StackedAreaChart(bundle, colors);

		SVGFrameTools.dropSVGFrame(chart, "StackedAreaChart Tester", 1200, 600);
	}

	/** {@code StackedAreaChartPainter} requires every value to be non-negative. */
	private static void clampToNonNegative(ITimeSeriesUnivariate timeSeries) {
		for (int i = 0; i < timeSeries.size(); i++)
			if (timeSeries.getValue(i) < 0)
				timeSeries.replaceValue(i, 0.0);
	}
}
