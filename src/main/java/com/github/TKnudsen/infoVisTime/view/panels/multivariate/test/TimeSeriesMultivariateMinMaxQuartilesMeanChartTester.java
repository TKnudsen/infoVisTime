package com.github.TKnudsen.infoVisTime.view.panels.multivariate.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.painters.multivariate.TimeSeriesMultivariatePainter;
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

		// no mouse-driven pan/zoom built in -- attach it explicitly. No representant
		// here, so the bundle's own union range sizes the handlers, matching how
		// the chart itself sized its axes.
		long xMin = TimeSeriesMultivariatePainter.getFirstTimestampAcrossBundle(bundle);
		long xMax = TimeSeriesMultivariatePainter.getLastTimestampAcrossBundle(bundle);

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				chart.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(chart);
		panningHandler.addNumberIntervalListener(chart);

		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, chart.getXPositionEncodingFunction());
		zoomingHandler.attachTo(chart);
		zoomingHandler.addNumberIntervalListener(chart);
	}
}
