package com.github.TKnudsen.infoVisTime.view.panels.multivariate.test;

import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import javax.swing.JPanel;

import com.github.TKnudsen.infoVisTime.view.panels.multivariate.TimeSeriesMultivariateChartWithPointSelection;
import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.SelectionHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;

import de.javagl.selection.SelectionModel;
import de.javagl.selection.SelectionModels;

/**
 * Manual demo for {@link TimeSeriesMultivariateChartWithPointSelection}.
 *
 * @since 2026
 */
public class TimeSeriesMultivariateChartWithPointSelectionTester {

	public static void main(String[] args) {

		// TIME SERIES
		ITimeSeriesMultivariate timeSeries = TimeSeriesGenerator.generateSyntheticTimeSeriesMultivariate(10, 1500);

		// TIME SERIES PAINTER PANEL
		TimeSeriesMultivariateChartWithPointSelection panel1 = new TimeSeriesMultivariateChartWithPointSelection(timeSeries);
		TimeSeriesMultivariateChartWithPointSelection panel2 = new TimeSeriesMultivariateChartWithPointSelection(timeSeries);
		JPanel panel = new JPanel(new GridLayout(2, 1));
		panel.add(panel1);
		panel.add(panel2);
		SVGFrameTools.dropSVGFrame(panel, "InfoVis TimeSeriesMultivariateChartWithPointSelection", 1200, 600);

		// SELECTION MODEL
		SelectionModel<Long> timeStampSelectionModel = SelectionModels.create();
		timeStampSelectionModel.addToSelection(LongStream.range(10, 40).boxed().collect(Collectors.toList()));
		timeStampSelectionModel.addToSelection(Arrays.asList(60L, 61L, 62L));

		// SELECTION HANDLER
		SelectionHandler<Long> selectionHandler = new SelectionHandler<>(timeStampSelectionModel);
		selectionHandler.attachTo(panel1);
		selectionHandler.setClickSelection(panel1);
		selectionHandler.setRectangleSelection(panel1);

		panel1.addChartPainter(new ChartPainter() {
			@Override
			public void draw(Graphics2D g2) {
				selectionHandler.draw(g2);
			}
		});

		panel1.setSelectedFunction(new Function<Long, Boolean>() {
			@Override
			public Boolean apply(Long t) {
				return selectionHandler.getSelectionModel().isSelected(t);
			}
		});
		panel2.setSelectedFunction(new Function<Long, Boolean>() {
			@Override
			public Boolean apply(Long t) {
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
