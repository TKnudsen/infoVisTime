package com.github.TKnudsen.infoVisTime.view.panels.bundle.juxtaposed;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import com.github.TKnudsen.infoVis.view.panels.InfoVisChartPanel;
import com.github.TKnudsen.infoVisTime.view.painters.axis.TimeAxisTools;
import com.github.TKnudsen.infoVisTime.view.panels.univariate.LineChart;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * <p>
 * Lays out one {@link LineChart} per series in {@code timeSeriesBundle}, one
 * row below another -- a small-multiples "juxtaposed" view, each row with its
 * own Y-axis but a shared x-axis world range (the min/max across the whole
 * bundle), plus a single dedicated x-axis strip at the bottom ({@link
 * #X_AXIS_HEIGHT} pixels tall) instead of every row drawing (or none drawing)
 * its own. 1:1 replacement for TimeSeriesLib's {@code
 * TimeSeriesMultivariateJuxtaposedPainter}, which instead drew a 2D grid
 * (always one row, columns side by side) of raw axis-owning painters via
 * {@code Grid2DPainterPainter} with no shared x-range or axis at all -- a
 * design that also doesn't fit infoVisTime's Chart-owns-axis split, since the
 * new composed painters have no axis of their own to draw. Using a genuine
 * column of {@link LineChart} panels instead keeps the per-row Y-axis for
 * free, rather than losing it in the port.
 * </p>
 *
 * <p>
 * The bottom strip's pixel alignment with the rows above it is not free: a
 * row's own left margin is however wide its Y-axis legend needs to be for
 * its own value range, which differs row to row -- two rows with different
 * value magnitudes would reserve different label widths and silently desync
 * the x pixel mapping between them, even with an identical x-axis world
 * range. Every row is therefore pinned to one shared {@link
 * #Y_AXIS_LEGEND_WIDTH}, and the bottom strip reserves the same width as a
 * blank spacer on its own left, so its axis ticks line up with every row's
 * chart rectangle, not just its own.
 * </p>
 *
 * @since 2026
 */
public class TimeSeriesJuxtaposedChart extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final double Y_AXIS_LEGEND_WIDTH = 50;
	private static final int X_AXIS_HEIGHT = 30;

	private final List<LineChart> charts = new ArrayList<>();

	public TimeSeriesJuxtaposedChart(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(new BorderLayout());

		long xMin = Long.MAX_VALUE;
		long xMax = Long.MIN_VALUE;
		for (ITimeSeriesUnivariate timeSeries : timeSeriesBundle) {
			xMin = Math.min(xMin, timeSeries.getFirstTimestamp());
			xMax = Math.max(xMax, timeSeries.getLastTimestamp());
		}

		JPanel rows = new JPanel(new GridLayout(timeSeriesBundle.size(), 1, 0, 4));
		for (ITimeSeriesUnivariate timeSeries : timeSeriesBundle) {
			LineChart chart = new LineChart(timeSeries);
			chart.setXAxisMinValue(xMin);
			chart.setXAxisMaxValue(xMax);
			chart.setDrawXAxis(false);
			chart.setDrawYAxis(true);
			chart.setYAxisLegendWidth(Y_AXIS_LEGEND_WIDTH);
			chart.setBorder(BorderFactory.createLineBorder(Color.GRAY));

			charts.add(chart);
			rows.add(chart);
		}
		add(rows, BorderLayout.CENTER);

		add(buildXAxisStrip(xMin, xMax), BorderLayout.SOUTH);
	}

	private JPanel buildXAxisStrip(long xMin, long xMax) {
		JPanel strip = new JPanel(new BorderLayout());
		strip.setPreferredSize(new Dimension(10, X_AXIS_HEIGHT));

		JPanel spacer = new JPanel();
		spacer.setOpaque(false);
		spacer.setPreferredSize(new Dimension((int) Y_AXIS_LEGEND_WIDTH, X_AXIS_HEIGHT));
		strip.add(spacer, BorderLayout.WEST);

		InfoVisChartPanel axisPanel = new InfoVisChartPanel();
		axisPanel.setPreferredSize(new Dimension(10, X_AXIS_HEIGHT));
		axisPanel.addChartPainter(TimeAxisTools.createTimeAxisPainter(xMin, xMax));
		strip.add(axisPanel, BorderLayout.CENTER);

		return strip;
	}

	public List<LineChart> getCharts() {
		return charts;
	}
}
