package com.github.TKnudsen.infoVisTime.view.panels.bundle.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundlePainter;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleMinMaxQuartilesMeanChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesBundleMinMaxQuartilesMeanChart}.
 *
 * @since 2026
 */
public class TimeSeriesBundleMinMaxQuartilesMeanChartTester {

	public static void main(String[] args) {
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		for (int i = 0; i < 7; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));

		TimeSeriesBundleMinMaxQuartilesMeanChart chart = new TimeSeriesBundleMinMaxQuartilesMeanChart(
				bundle);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesBundleMinMaxQuartilesMeanChart Tester", 1000, 400);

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
