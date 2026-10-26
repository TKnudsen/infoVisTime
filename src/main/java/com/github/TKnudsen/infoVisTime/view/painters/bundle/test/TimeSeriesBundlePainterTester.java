package com.github.TKnudsen.infoVisTime.view.painters.bundle.test;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JPanel;

import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundlePainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.timeseries.data.dataGeneration.TimeSeriesGenerator;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Manual demo for {@link TimeSeriesBundlePainter}: a bundle of five synthetic
 * time series, each drawn in its own color, hosted directly on a minimal
 * axis-owning {@link TimeSeriesChart}. The checkbox legend makes the series
 * selectable -- a selected series is emphasized (full color, thick line), an
 * unselected one is dimmed -- driven through the painter's per-series
 * {@link ShapeAttributes}. Right-drag pans, wheel zooms.
 *
 * @since 2026
 */
public class TimeSeriesBundlePainterTester {

	private static final Color[] COLORS = { new Color(0x1f77b4), new Color(0xd62728), new Color(0x2ca02c),
			new Color(0x9467bd), new Color(0xff7f0e) };

	public static void main(String[] args) {
		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		for (int i = 0; i < 5; i++)
			bundle.add(TimeSeriesGenerator.generateSyntheticTimeSeriesUnivariateRandomWalk(50.0, 300));

		TimeSeriesBundlePainter painter = new TimeSeriesBundlePainter(null, bundle);

		boolean[] selected = new boolean[bundle.size()];
		Arrays.fill(selected, true);
		applyEmphasis(painter, bundle, selected);

		BundleChart chart = new BundleChart(painter, bundle);

		JPanel legend = new JPanel(new GridLayout(0, 1, 0, 2));
		legend.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		for (int i = 0; i < bundle.size(); i++) {
			final int index = i;
			JCheckBox box = new JCheckBox("series " + (i + 1), true);
			box.setForeground(COLORS[i % COLORS.length]);
			box.addActionListener(e -> {
				selected[index] = box.isSelected();
				applyEmphasis(painter, bundle, selected);
				chart.repaint();
			});
			legend.add(box);
		}

		JPanel content = new JPanel(new BorderLayout(8, 0));
		content.add(chart, BorderLayout.CENTER);
		content.add(legend, BorderLayout.EAST);
		SVGFrameTools.dropSVGFrame(content, "TimeSeriesBundlePainter Tester -- 5 selectable series", 1000, 450);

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

	/** Emphasizes selected series (full color, thick) and dims unselected ones. */
	private static void applyEmphasis(TimeSeriesBundlePainter painter, List<ITimeSeriesUnivariate> bundle,
			boolean[] selected) {
		for (int i = 0; i < bundle.size(); i++) {
			Color base = COLORS[i % COLORS.length];
			if (selected[i])
				painter.setTimeSeriesShapeAttributes(bundle.get(i), new ShapeAttributes(base, new BasicStroke(2.6f)));
			else {
				Color dim = new Color(base.getRed(), base.getGreen(), base.getBlue(), 40);
				painter.setTimeSeriesShapeAttributes(bundle.get(i), new ShapeAttributes(dim, new BasicStroke(1.0f)));
			}
		}
	}

	/** Minimal axis-owning host that draws exactly one {@link TimeSeriesBundlePainter}. */
	private static final class BundleChart extends TimeSeriesChart {

		private static final long serialVersionUID = 1L;

		private final TimeSeriesBundlePainter painter;

		BundleChart(TimeSeriesBundlePainter painter, List<ITimeSeriesUnivariate> bundle) {
			super();
			this.painter = painter;
			initializeXAxisPainter(TimeSeriesBundlePainter.getFirstTimestampAcrossBundle(bundle),
					TimeSeriesBundlePainter.getLastTimestampAcrossBundle(bundle));
			initializeYAxisPainter(TimeSeriesBundlePainter.getMinValueAcrossBundle(bundle),
					TimeSeriesBundlePainter.getMaxValueAcrossBundle(bundle));
			addChartPainter(painter, true, true);
		}

		@Override
		public void setPaint(java.awt.Paint paint) {
			painter.setPaint(paint);
		}

		@Override
		public void setStroke(BasicStroke stroke) {
			painter.setStroke(stroke);
		}
	}
}
