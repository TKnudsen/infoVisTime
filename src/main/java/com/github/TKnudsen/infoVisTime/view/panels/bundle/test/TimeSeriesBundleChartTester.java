package com.github.TKnudsen.infoVisTime.view.panels.bundle.test;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JPanel;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.SelectionHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundlePainter;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleChartWithSeriesSelection;
import com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleRepresentantChart;
import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

import de.javagl.selection.SelectionModel;
import de.javagl.selection.SelectionModels;

/**
 * Manual demo for {@link TimeSeriesBundleChartWithSeriesSelection} (the
 * selectable {@link com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleChart}),
 * using both the panel and the {@link TimeSeriesBundlePainter} it pairs with.
 * Five synthetic series are shown in two stacked charts over the same data:
 * <ul>
 * <li>top: the selectable bundle panel (one painter per series);</li>
 * <li>bottom: a {@link TimeSeriesBundleRepresentantChart} hosting a single
 * {@link TimeSeriesBundlePainter} for the same bundle.</li>
 * </ul>
 * The series are selectable two ways, both driving one shared selection model:
 * click (or rubber-band drag) a line in the top chart, or toggle a checkbox in
 * the legend. A selected series is emphasized (full colour, thick), an
 * unselected one is dimmed -- in the panel and the painter alike. Right-drag
 * pans both charts, the wheel zooms both.
 *
 * @since 2026
 */
public class TimeSeriesBundleChartTester {

	private static final Color[] COLORS = { new Color(0x1f77b4), new Color(0xd62728), new Color(0x2ca02c),
			new Color(0x9467bd), new Color(0xff7f0e) };

	public static void main(String[] args) {
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		for (int i = 0; i < 5; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));

		TimeSeriesBundleChartWithSeriesSelection panel = new TimeSeriesBundleChartWithSeriesSelection(bundle);
		panel.setUseSelectionColor(false); // appearance is driven explicitly below, per series
		TimeSeriesBundleRepresentantChart painterChart = new TimeSeriesBundleRepresentantChart(null, bundle);

		// one selection model behind both selection types (click/drag and checkboxes)
		SelectionModel<ITimeSeries<? extends Double>> model = SelectionModels.create();

		JCheckBox[] boxes = new JCheckBox[bundle.size()];
		JPanel legend = new JPanel(new GridLayout(0, 1, 0, 2));
		legend.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		for (int i = 0; i < bundle.size(); i++) {
			final ITimeSeriesUnivariate ts = bundle.get(i);
			JCheckBox box = new JCheckBox("series " + (i + 1), true);
			box.setForeground(COLORS[i % COLORS.length]);
			box.addActionListener(e -> {
				if (box.isSelected())
					model.addToSelection(ts);
				else
					model.removeFromSelection(ts);
			});
			boxes[i] = box;
			legend.add(box);
		}

		// in-chart selection: click a line, or drag a rectangle over lines
		SelectionHandler<ITimeSeries<? extends Double>> selectionHandler = new SelectionHandler<>(model);
		selectionHandler.attachTo(panel);
		selectionHandler.setClickSelection(panel);
		selectionHandler.setRectangleSelection(panel);
		panel.addChartPainter(new ChartPainter() {
			@Override
			public void draw(Graphics2D g2) {
				selectionHandler.draw(g2);
			}
		});

		// keep both charts and the checkboxes in sync with the model
		model.addSelectionListener(event -> {
			for (int i = 0; i < bundle.size(); i++)
				boxes[i].setSelected(model.isSelected(bundle.get(i)));
			applyEmphasis(panel, painterChart, bundle, model);
			panel.repaint();
			painterChart.repaint();
		});

		model.setSelection(bundle); // start with all series selected
		applyEmphasis(panel, painterChart, bundle, model);

		JPanel charts = new JPanel(new GridLayout(2, 1, 0, 6));
		charts.add(panel);
		charts.add(painterChart);
		JPanel content = new JPanel(new BorderLayout(8, 0));
		content.add(charts, BorderLayout.CENTER);
		content.add(legend, BorderLayout.EAST);
		SVGFrameTools.dropSVGFrame(content, "TimeSeriesBundleChart Tester -- panel + painter, selectable lines", 1100,
				640);

		long xMin = TimeSeriesBundlePainter.getFirstTimestampAcrossBundle(bundle);
		long xMax = TimeSeriesBundlePainter.getLastTimestampAcrossBundle(bundle);
		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(xMin, xMax,
				panel.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(panel);
		panningHandler.addNumberIntervalListener(panel);
		panningHandler.addNumberIntervalListener(painterChart);
		ZoomingHandler zoomingHandler = new ZoomingHandler(xMin, xMax, panel.getXPositionEncodingFunction());
		zoomingHandler.attachTo(panel);
		zoomingHandler.addNumberIntervalListener(panel);
		zoomingHandler.addNumberIntervalListener(painterChart);
	}

	/** Colours and emphasizes each series in both the panel and the painter, from the model. */
	private static void applyEmphasis(TimeSeriesBundleChartWithSeriesSelection panel,
			TimeSeriesBundleRepresentantChart painterChart, List<ITimeSeriesUnivariate> bundle,
			SelectionModel<ITimeSeries<? extends Double>> model) {
		for (int i = 0; i < bundle.size(); i++) {
			ITimeSeriesUnivariate ts = bundle.get(i);
			Color base = COLORS[i % COLORS.length];
			boolean on = model.isSelected(ts);
			Color color = on ? base : new Color(base.getRed(), base.getGreen(), base.getBlue(), 40);
			BasicStroke stroke = new BasicStroke(on ? 2.6f : 1.0f);
			panel.setPaint(ts, color);
			panel.setStroke(ts, stroke);
			painterChart.setTimeSeriesShapeAttributes(ts, new ShapeAttributes(color, stroke));
		}
	}
}
