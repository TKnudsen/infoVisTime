package com.github.TKnudsen.infoVisTime.view.panels.bundle.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleRepresentantChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesBundleRepresentantChart}.
 *
 * @since 2026
 */
public class TimeSeriesBundleRepresentantChartTester {

	public static void main(String[] args) {
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		for (int i = 0; i < 5; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));

		ITimeSeriesUnivariate representant = bundle.get(0);
		TimeSeriesBundleRepresentantChart chart = new TimeSeriesBundleRepresentantChart(representant, bundle);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesBundleRepresentantChart Tester", 1000, 400);

		// no mouse-driven pan/zoom built in -- attach it explicitly
		long xMin = representant.getFirstTimestamp();
		long xMax = representant.getLastTimestamp();

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				chart.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(chart);
		panningHandler.addNumberIntervalListener(chart);

		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, chart.getXPositionEncodingFunction());
		zoomingHandler.attachTo(chart);
		zoomingHandler.addNumberIntervalListener(chart);
	}
}
