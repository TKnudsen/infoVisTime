package com.github.TKnudsen.infoVisTime.view.panels.uncertainty;

import java.awt.BasicStroke;
import java.awt.Paint;

import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.painters.uncertainty.ValueUncertaintyRangePainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * Shared base for a {@link TimeSeriesChart} hosting a single
 * {@link ValueUncertaintyRangePainter} (a main series plus a lower/upper
 * bound) -- axis sizing (the y-axis must cover all three series, not just
 * the main one) and the bound shape-attribute passthroughs are identical
 * regardless of which concrete painter draws the bounds; only painter
 * construction differs per subclass.
 *
 * @since 2026
 */
public abstract class ValueUncertaintyRangeChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	protected final ValueUncertaintyRangePainter painter;

	protected ValueUncertaintyRangeChart(ValueUncertaintyRangePainter painter,
			ITimeSeries<? extends Double> timeSeries, ITimeSeries<? extends Double> lowerBound,
			ITimeSeries<? extends Double> upperBound) {
		super();

		this.painter = painter;

		initializeXAxisPainter(timeSeries.getFirstTimestamp(), timeSeries.getLastTimestamp());

		double min = Math.min(TimeSeriesTools.getMinValue(timeSeries),
				Math.min(TimeSeriesTools.getMinValue(lowerBound), TimeSeriesTools.getMinValue(upperBound)));
		double max = Math.max(TimeSeriesTools.getMaxValue(timeSeries),
				Math.max(TimeSeriesTools.getMaxValue(lowerBound), TimeSeriesTools.getMaxValue(upperBound)));
		initializeYAxisPainter(min, max);

		addChartPainter(painter, true, true);
	}

	public ShapeAttributes getLowerBoundShapeAttributes() {
		return painter.getLowerBoundShapeAttributes();
	}

	public void setLowerBoundShapeAttributes(ShapeAttributes lowerBoundShapeAttributes) {
		painter.setLowerBoundShapeAttributes(lowerBoundShapeAttributes);
	}

	public ShapeAttributes getUpperBoundShapeAttributes() {
		return painter.getUpperBoundShapeAttributes();
	}

	public void setUpperBoundShapeAttributes(ShapeAttributes upperBoundShapeAttributes) {
		painter.setUpperBoundShapeAttributes(upperBoundShapeAttributes);
	}

	@Override
	public void setPaint(Paint paint) {
		painter.setPaint(paint);
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		painter.setStroke(stroke);
	}
}
