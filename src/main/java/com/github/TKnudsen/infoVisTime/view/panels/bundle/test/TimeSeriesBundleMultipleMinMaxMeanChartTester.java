package com.github.TKnudsen.infoVisTime.view.panels.bundle.test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundlePainter;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleMultipleMinMaxMeanChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.multivariate.TimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesBundleMultipleMinMaxMeanChart}.
 *
 * @since 2026
 */
public class TimeSeriesBundleMultipleMinMaxMeanChartTester {

	public static void main(String[] args) {
		List<Color> colors = Arrays.asList(Color.BLUE, Color.RED, Color.GREEN.darker());

		List<ITimeSeriesMultivariate> timeSeriesBundles = new ArrayList<>();
		List<ITimeSeriesUnivariate> flattened = new ArrayList<>();
		for (int b = 0; b < colors.size(); b++) {
			List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
			for (int i = 0; i < 6; i++)
				bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));
			timeSeriesBundles.add(new TimeSeriesMultivariate(bundle));
			flattened.addAll(bundle);
		}

		TimeSeriesBundleMultipleMinMaxMeanChart chart = new TimeSeriesBundleMultipleMinMaxMeanChart(null,
				timeSeriesBundles, colors);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesBundleMultipleMinMaxMeanChart Tester", 1000, 400);

		// no mouse-driven pan/zoom built in -- attach it explicitly. No representant
		// here, so the flattened union across every sub-bundle sizes the handlers,
		// matching how the chart itself sized its axes.
		long xMin = TimeSeriesBundlePainter.getFirstTimestampAcrossBundle(flattened);
		long xMax = TimeSeriesBundlePainter.getLastTimestampAcrossBundle(flattened);

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				chart.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(chart);
		panningHandler.addNumberIntervalListener(chart);

		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, chart.getXPositionEncodingFunction());
		zoomingHandler.attachTo(chart);
		zoomingHandler.addNumberIntervalListener(chart);
	}
}
