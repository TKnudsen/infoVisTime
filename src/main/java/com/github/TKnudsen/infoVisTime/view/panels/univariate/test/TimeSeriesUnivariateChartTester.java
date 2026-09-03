package com.github.TKnudsen.infoVisTime.view.panels.univariate.test;

import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import javax.swing.JPanel;

import com.github.TKnudsen.infoVisTime.view.panels.univariate.TimeSeriesUnivariateChart;
import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.SelectionHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

import de.javagl.selection.SelectionModel;
import de.javagl.selection.SelectionModels;

/**
 * Manual demo for {@link TimeSeriesUnivariateChart}.
 *
 * @since 2026
 */
public class TimeSeriesUnivariateChartTester {

	public static void main(String[] args) {

		// TIME SERIES
		ITimeSeriesUnivariate timeSeries = TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 1500);
		timeSeries.replaceValue(7, Double.NaN);
		timeSeries.replaceValue(11, Double.NaN);
		timeSeries.replaceValue(12, Double.NaN);
		timeSeries.replaceValue(13, Double.NaN);
		timeSeries.replaceValue(14, Double.NaN);

		// TIME SERIES PAINTER PANEL
		TimeSeriesUnivariateChart panel1 = new TimeSeriesUnivariateChart(timeSeries);
		TimeSeriesUnivariateChart panel2 = new TimeSeriesUnivariateChart(timeSeries);
		JPanel panel = new JPanel(new GridLayout(2, 1));
		panel.add(panel1);
		panel.add(panel2);
		SVGFrameTools.dropSVGFrame(panel, "InfoVis TimeSeries Painter Panel", 1200, 600);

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

		panel1.setSelectedFunction(t -> selectionHandler.getSelectionModel().isSelected(t));
		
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
