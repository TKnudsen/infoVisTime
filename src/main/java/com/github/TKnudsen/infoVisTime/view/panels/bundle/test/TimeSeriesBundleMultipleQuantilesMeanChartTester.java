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
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleMultipleQuantilesMeanChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.multivariate.TimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesBundleMultipleQuantilesMeanChart}.
 *
 * @since 2026
 */
public class TimeSeriesBundleMultipleQuantilesMeanChartTester {

	public static void main(String[] args) {
		List<Color> colors = Arrays.asList(Color.BLUE, Color.RED, Color.GREEN.darker());

		// A wider sub-bundle (18 series each) and a real quantile cutoff (0.25) --
		// see TimeSeriesBundleQuantilesMeanChartTester's own note: with few series
		// and a shallow cutoff, the quantile band sits almost exactly where the
		// true min/max already is, making this look near-identical to
		// TimeSeriesBundleMultipleMinMaxMeanChart instead of visibly narrower.
		List<ITimeSeriesMultivariate> timeSeriesBundles = new ArrayList<>();
		List<ITimeSeriesUnivariate> flattened = new ArrayList<>();
		for (int b = 0; b < colors.size(); b++) {
			List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
			for (int i = 0; i < 18; i++)
				bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));
			timeSeriesBundles.add(new TimeSeriesMultivariate(bundle));
			flattened.addAll(bundle);
		}

		TimeSeriesBundleMultipleQuantilesMeanChart chart = new TimeSeriesBundleMultipleQuantilesMeanChart(null,
				timeSeriesBundles, colors, 0.25);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesBundleMultipleQuantilesMeanChart Tester", 1000, 400);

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
