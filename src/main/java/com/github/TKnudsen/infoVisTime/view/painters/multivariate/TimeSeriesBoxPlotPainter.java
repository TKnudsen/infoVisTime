package com.github.TKnudsen.infoVisTime.view.painters.multivariate;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVis.view.chartLayouts.GridChartRectangleLayout;
import com.github.TKnudsen.infoVis.view.painters.boxplot.BoxPlotVerticalPainter;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * A multivariate {@link TimeSeriesPainter}: draws one vertical box plot per
 * time bin, each summarizing the distribution of {@code timeSeriesBundle}'s
 * values falling in that bin -- a row of box plots along the time axis rather
 * than a line. 1:1 replacement for TimeSeriesLib's
 * {@code TimeSeriesListBoxPlotPainter}, with the differences below.
 * </p>
 *
 * <p>
 * Constructed against a representative (mean) series purely so the base
 * {@link TimeSeriesPainter} machinery (NaN handling, position encoding) has
 * something to initialize against; {@link #drawChart} replaces the inherited
 * line rendering with the box-plot grid entirely -- the representative
 * series itself is never drawn as a line.
 * </p>
 *
 * <p>
 * <b>Two real behavior differences from the original</b>, both consequences
 * of {@link TimeSeriesPainter} not owning an axis the way TimeSeriesLib's
 * axis-owning painters did:
 * <ul>
 * <li>Bin boundaries are no longer aligned to the shared x-axis's own tick
 * marks (the original read {@code xAxisPainter.getMarkerPositionsWithLabels()}
 * to align bins with wherever the axis happened to place its labels). Bins
 * are instead spaced evenly across the chart rectangle's own pixel width,
 * sized close to {@link #getBarWidthMin()} -- independent of the axis's own
 * label placement, which this painter has no reference to at all.</li>
 * <li>The y-axis is no longer auto-widened to fit the computed box plots'
 * own max (the original mutated its owned y-axis painter directly). Use
 * {@link #getMaxValueAcrossBundle(List)} (and its {@code Min}/{@code
 * FirstTimestamp}/{@code LastTimestamp} siblings) to size the enclosing
 * panel's axes yourself before constructing it, the same way any other
 * composed {@link TimeSeriesPainter} caller does.</li>
 * </ul>
 * A third, minor difference: log-scale is no longer mirrored onto each box
 * plot's own encoding automatically -- {@link TimeSeriesPainter} has no
 * log-scale concept of its own to read in the first place (unlike the
 * axis-owning original), and this was unexercised in practice regardless
 * (zero real callers of the original class at the time of this port).
 * </p>
 *
 * @version 1.0 ported to infoVisTime in 2026
 * @since 2016
 */
public class TimeSeriesBoxPlotPainter extends TimeSeriesPainter {

	protected final List<ITimeSeriesUnivariate> timeSeriesBundle;

	private double barWidthMin = 5;
	private double barSpacingMin = 2.5;

	protected List<BoxPlotVerticalPainter> boxPlotGrid;

	public TimeSeriesBoxPlotPainter(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(TimeSeriesTools.getMeanTimeSeries(timeSeriesBundle));

		this.timeSeriesBundle = timeSeriesBundle;
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (getChartRectangle() == null)
			return;

		refreshGrid();
	}

	private void refreshGrid() {
		Rectangle2D chartRectangle = getChartRectangle();
		if (chartRectangle == null || chartRectangle.getWidth() <= 0)
			return;

		int binCount = Math.max(1, (int) (chartRectangle.getWidth() / (barWidthMin + barSpacingMin)));

		GridChartRectangleLayout gridRectangleLayout = new GridChartRectangleLayout(binCount, 1, barSpacingMin);
		gridRectangleLayout.setRectangle(chartRectangle);

		Double yMin = getYPositionEncodingFunction().getMinWorldValue().doubleValue();
		Double yMax = getYPositionEncodingFunction().getMaxWorldValue().doubleValue();

		boxPlotGrid = new ArrayList<>();

		for (Rectangle2D[] row : gridRectangleLayout.getRectangleMatrix()) {
			Rectangle2D r = row[0];

			long l1 = getXPositionEncodingFunction().inverseMapping(r.getMinX()).longValue();
			long l2 = getXPositionEncodingFunction().inverseMapping(r.getMaxX()).longValue();

			List<Double> valuesPerBoxPlot = new ArrayList<>();
			for (ITimeSeriesUnivariate ts : timeSeriesBundle) {
				if (l1 > ts.getLastTimestamp() || l2 < ts.getFirstTimestamp())
					continue;

				double value = TimeSeriesTools.getValueFromInterval(ts, l1, l2);
				if (!Double.isNaN(value))
					valuesPerBoxPlot.add(value);
			}

			if (valuesPerBoxPlot.isEmpty())
				continue;

			BoxPlotVerticalPainter painter = new BoxPlotVerticalPainter(valuesPerBoxPlot);
			painter.getPositionEncodingFunction().setMinWorldValue(yMin);
			painter.getPositionEncodingFunction().setMaxWorldValue(yMax);
			painter.setRectangle(r);
			painter.setPaint(getPaint());
			painter.setBackgroundPaint(null);
			boxPlotGrid.add(painter);
		}
	}

	@Override
	public void drawChart(Graphics2D g2, boolean drawPath, boolean drawDots) {
		if (getChartRectangle() == null || boxPlotGrid == null)
			return;

		Graphics2D g = (Graphics2D) g2.create();
		g.clip(getChartRectangle());

		for (BoxPlotVerticalPainter painter : boxPlotGrid)
			painter.draw(g);
	}

	@Override
	public void setColor(Color color) {
		super.setColor(color);

		if (boxPlotGrid != null)
			for (BoxPlotVerticalPainter painter : boxPlotGrid)
				painter.setColor(color);
	}

	@Override
	public void setPaint(Paint paint) {
		super.setPaint(paint);

		if (boxPlotGrid != null)
			for (BoxPlotVerticalPainter painter : boxPlotGrid)
				painter.setPaint(paint);
	}

	public double getBarWidthMin() {
		return barWidthMin;
	}

	public void setBarWidthMin(double barWidthMin) {
		this.barWidthMin = barWidthMin;
	}

	public double getBarSpacingMin() {
		return barSpacingMin;
	}

	public void setBarSpacingMin(double barSpacingMin) {
		this.barSpacingMin = barSpacingMin;
	}

	/**
	 * The earliest timestamp across every series in {@code timeSeriesBundle} --
	 * use to size the enclosing panel's x-axis before constructing it, since
	 * this painter no longer widens an axis it doesn't own.
	 */
	public static long getFirstTimestampAcrossBundle(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		long min = Long.MAX_VALUE;
		for (ITimeSeriesUnivariate ts : timeSeriesBundle)
			min = Math.min(min, ts.getFirstTimestamp());
		return min;
	}

	/** See {@link #getFirstTimestampAcrossBundle}. */
	public static long getLastTimestampAcrossBundle(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		long max = Long.MIN_VALUE;
		for (ITimeSeriesUnivariate ts : timeSeriesBundle)
			max = Math.max(max, ts.getLastTimestamp());
		return max;
	}

	/** See {@link #getFirstTimestampAcrossBundle}. */
	public static double getMinValueAcrossBundle(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		return TimeSeriesTools.getMinValue(timeSeriesBundle);
	}

	/** See {@link #getFirstTimestampAcrossBundle}. */
	public static double getMaxValueAcrossBundle(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		return TimeSeriesTools.getMaxValue(timeSeriesBundle);
	}
}
