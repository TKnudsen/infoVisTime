package com.github.TKnudsen.infoVisTime.view.panels.bundle.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundlePainter;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleQuantilesMeanChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesBundleQuantilesMeanChart}.
 *
 * @since 2026
 */
public class TimeSeriesBundleQuantilesMeanChartTester {

	public static void main(String[] args) {
		// A wider bundle (20 series) and a real quantile cutoff (0.25, i.e. the
		// 25th/75th percentile band) -- with only a handful of series and a
		// shallow cutoff close to 0, the quantile band sits almost exactly where
		// the true min/max already is, making this look near-identical to
		// TimeSeriesBundleMinMaxMeanChart instead of visibly narrower.
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		for (int i = 0; i < 20; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));

		TimeSeriesBundleQuantilesMeanChart chart = new TimeSeriesBundleQuantilesMeanChart(null, bundle,
				0.25);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesBundleQuantilesMeanChart Tester", 1000, 400);

		// no mouse-driven pan/zoom built in -- attach it explicitly. No representant
		// here, so the bundle's own union range sizes the handlers, matching how
		// the chart itself sized its axes.
		long xMin = TimeSeriesBundlePainter.getFirstTimestampAcrossBundle(bundle);
		long xMax = TimeSeriesBundlePainter.getLastTimestampAcrossBundle(bundle);

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				chart.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(chart);
		panningHandler.addNumberIntervalListener(chart);

		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, chart.getXPositionEncodingFunction());
		zoomingHandler.attachTo(chart);
		zoomingHandler.addNumberIntervalListener(chart);
	}
}
