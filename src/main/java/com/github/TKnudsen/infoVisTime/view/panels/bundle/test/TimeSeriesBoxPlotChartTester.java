package com.github.TKnudsen.infoVisTime.view.panels.multivariate.test;

import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.painters.multivariate.TimeSeriesBoxPlotPainter;
import com.github.TKnudsen.infoVisTime.view.panels.multivariate.TimeSeriesBoxPlotChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesBoxPlotChart}.
 *
 * @since 2026
 */
public class TimeSeriesBoxPlotChartTester {

	public static void main(String[] args) {
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		for (int i = 0; i < 8; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));

		TimeSeriesBoxPlotChart chart = new TimeSeriesBoxPlotChart(bundle);

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesBoxPlotChart Tester", 1000, 400);

		// no mouse-driven pan/zoom built in -- attach it explicitly
		long xMin = TimeSeriesBoxPlotPainter.getFirstTimestampAcrossBundle(bundle);
		long xMax = TimeSeriesBoxPlotPainter.getLastTimestampAcrossBundle(bundle);

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				chart.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(chart);
		panningHandler.addNumberIntervalListener(chart);

		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, chart.getXPositionEncodingFunction());
		zoomingHandler.attachTo(chart);
		zoomingHandler.addNumberIntervalListener(chart);
	}
}
