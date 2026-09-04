package com.github.TKnudsen.infoVisTime.view.panels.multivariate.test;

import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.function.Function;

import javax.swing.JPanel;

import com.github.TKnudsen.infoVisTime.view.panels.multivariate.TimeSeriesMultivariateChartWithSeriesSelection;
import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.SelectionHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;

import de.javagl.selection.SelectionModel;
import de.javagl.selection.SelectionModels;

/**
 * Manual demo for {@link TimeSeriesMultivariateChartWithSeriesSelection}.
 *
 * @since 2026
 */
public class TimeSeriesMultivariateChartWithSeriesSelectionTester {

	public static void main(String[] args) {

		// TIME SERIES
		ITimeSeriesMultivariate timeSeries = TimeSeriesGenerator.generateSyntheticTimeSeriesMultivariate(10, 1500);

		// TIME SERIES PAINTER PANEL
		TimeSeriesMultivariateChartWithSeriesSelection panel1 = new TimeSeriesMultivariateChartWithSeriesSelection(
				timeSeries.getTimeSeriesList());
		TimeSeriesMultivariateChartWithSeriesSelection panel2 = new TimeSeriesMultivariateChartWithSeriesSelection(
				timeSeries.getTimeSeriesList());
		JPanel panel = new JPanel(new GridLayout(2, 1));
		panel.add(panel1);
		panel.add(panel2);
		SVGFrameTools.dropSVGFrame(panel, "InfoVis TimeSeriesMultivariateChartWithPointSelection", 1200, 600);

		// SELECTION MODEL
		SelectionModel<ITimeSeries<? extends Double>> timeStampSelectionModel = SelectionModels.create();

		// SELECTION HANDLER
		SelectionHandler<ITimeSeries<? extends Double>> selectionHandler = new SelectionHandler<>(
				timeStampSelectionModel);
		selectionHandler.attachTo(panel1);
		selectionHandler.setClickSelection(panel1);
		selectionHandler.setRectangleSelection(panel1);

		panel1.addChartPainter(new ChartPainter() {
			@Override
			public void draw(Graphics2D g2) {
				selectionHandler.draw(g2);
			}
		});

		panel1.setSelectedFunction(new Function<ITimeSeries<? extends Double>, Boolean>() {
			@Override
			public Boolean apply(ITimeSeries<? extends Double> t) {
				return selectionHandler.getSelectionModel().isSelected(t);
			}
		});
		panel2.setSelectedFunction(new Function<ITimeSeries<? extends Double>, Boolean>() {
			@Override
			public Boolean apply(ITimeSeries<? extends Double> t) {
				return selectionHandler.getSelectionModel().isSelected(t);
			}
		});

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(timeSeries.getFirstTimestamp(),
				timeSeries.getLastTimestamp(), panel1.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(panel1);
		// panningHandler.setPositionEncodingFunction(panel1.getXPositionEncodingFunction());
		panningHandler.addNumberIntervalListener(panel1);
		panningHandler.addNumberIntervalListener(panel2);

		ZoomingHandler zoomingHandler = new ZoomingHandler(timeSeries.getFirstTimestamp(),
				timeSeries.getLastTimestamp(), panel1.getXPositionEncodingFunction());
		zoomingHandler.attachTo(panel1);
		// zoomingHandler.setPositionEncodingFunction(panel1.getXPositionEncodingFunction());
		zoomingHandler.addNumberIntervalListener(panel1);
		zoomingHandler.addNumberIntervalListener(panel2);
	}

}
