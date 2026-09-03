package com.github.TKnudsen.infoVisTime.view.panels.univariate.test;

import java.awt.GridLayout;

import javax.swing.JPanel;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.HorizonGraphChart;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.MirroredHorizonGraphChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * Manual demo for {@link HorizonGraphChart} and {@link MirroredHorizonGraphChart}.
 *
 * @since 2026
 */
public class HorizonGraphChartTester {

	public static void main(String[] args) {
		ITimeSeriesUnivariate timeSeries = TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0,
				300);

		double origin = TimeSeriesTools.getMean(timeSeries);

		HorizonGraphChart horizonGraphChart = new HorizonGraphChart(timeSeries, origin, 3);
		MirroredHorizonGraphChart mirroredHorizonGraphChart = new MirroredHorizonGraphChart(timeSeries, origin, 5);

		JPanel panel = new JPanel(new GridLayout(2, 1));
		panel.add(horizonGraphChart);
		panel.add(mirroredHorizonGraphChart);

		SVGFrameTools.dropSVGFrame(panel, "HorizonGraphChart / MirroredHorizonGraphChart Tester", 1000, 300);

		// neither chart has mouse-driven pan/zoom built in -- attach it to the
		// first chart, keep both charts' intervals in sync
		long xMin = timeSeries.getFirstTimestamp();
		long xMax = timeSeries.getLastTimestamp();

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				horizonGraphChart.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(horizonGraphChart);
		panningHandler.addNumberIntervalListener(horizonGraphChart);
		panningHandler.addNumberIntervalListener(mirroredHorizonGraphChart);

		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, horizonGraphChart.getXPositionEncodingFunction());
		zoomingHandler.attachTo(horizonGraphChart);
		zoomingHandler.addNumberIntervalListener(horizonGraphChart);
		zoomingHandler.addNumberIntervalListener(mirroredHorizonGraphChart);
	}
}
