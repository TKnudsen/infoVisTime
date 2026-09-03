package com.github.TKnudsen.infoVisTime.view.painters.uncertainty;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.List;

import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * <p>
 * A {@link ValueUncertaintyRangePainter} that draws both bounds as ordinary
 * connected lines, same as the main series itself -- three lines on one
 * chart. 1:1 replacement for TimeSeriesLib's
 * {@code LineChartValueUncertaintyRangePainter}.
 * </p>
 *
 * @version 1.0 ported to infoVisTime in 2026 -- the original TimeSeriesLib
 *          class carries no {@code @since}/copyright date of its own, and
 *          none of its package siblings do either, so no original year is
 *          claimed here
 */
public class LineChartValueUncertaintyRangePainter extends ValueUncertaintyRangePainter {

	public LineChartValueUncertaintyRangePainter(ITimeSeries<? extends Double> timeSeries,
			ITimeSeries<? extends Double> lowerBound, ITimeSeries<? extends Double> upperBound) {
		super(timeSeries, lowerBound, upperBound);
	}

	@Override
	protected void drawUpperBound(Graphics2D g2) {
		drawBoundLine(g2, upperBoundPoints, getUpperBoundShapeAttributes());
	}

	@Override
	protected void drawLowerBound(Graphics2D g2) {
		drawBoundLine(g2, lowerBoundPoints, getLowerBoundShapeAttributes());
	}

	/**
	 * Draws {@code points} as a connected line, delegating the clamp-and-bridge
	 * segment algorithm to {@link #drawScreenPoints} -- same algorithm
	 * {@link com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter}
	 * uses for the main series, applied here to a bound series instead.
	 */
	private void drawBoundLine(Graphics2D g2, List<Point2D> points, ShapeAttributes shapeAttributes) {
		if (shapeAttributes == null || shapeAttributes.getColor() == null)
			return;

		drawScreenPoints(g2, points, shapeAttributes.getColor(), shapeAttributes.getStroke(), true);
	}
}
