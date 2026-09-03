package com.github.TKnudsen.infoVisTime.view.painters.uncertainty;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Objects;

import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * <p>
 * A {@link TimeSeriesPainter} for a main series accompanied by a lower-bound
 * and upper-bound series of the same length (e.g. a confidence interval or
 * forecast range), drawn by subclasses in {@link #drawLowerBound}/
 * {@link #drawUpperBound}.
 * </p>
 *
 * <p>
 * Unlike TimeSeriesLib's {@code ValueUncertaintyRangePainter} (which owned
 * its y-axis directly and widened it to cover both bounds automatically),
 * this class has no axis to widen -- axis ownership lives on the enclosing
 * panel now. <b>The caller is responsible for sizing the enclosing panel's
 * y-axis to cover {@code lowerBound}/{@code upperBound} as well as the main
 * series</b>, e.g. by taking the min/max across all three series before
 * constructing that panel.
 * </p>
 *
 * @version 1.0 ported to infoVisTime in 2026 -- the original TimeSeriesLib
 *          class carries no {@code @since}/copyright date of its own, and
 *          none of its package siblings do either, so no original year is
 *          claimed here
 */
public abstract class ValueUncertaintyRangePainter extends TimeSeriesPainter {

	private final ITimeSeries<? extends Double> lowerBound;
	private final ITimeSeries<? extends Double> upperBound;

	protected List<Point2D> lowerBoundPoints;
	protected List<Point2D> upperBoundPoints;

	private ShapeAttributes lowerBoundShapeAttributes = new ShapeAttributes(Color.BLUE, DisplayTools.standardStroke);
	private ShapeAttributes upperBoundShapeAttributes = new ShapeAttributes(Color.ORANGE,
			DisplayTools.standardStroke);

	public ValueUncertaintyRangePainter(ITimeSeries<? extends Double> timeSeries,
			ITimeSeries<? extends Double> lowerBound, ITimeSeries<? extends Double> upperBound) {
		super(timeSeries);

		Objects.requireNonNull(lowerBound, "lowerBound must not be null");
		Objects.requireNonNull(upperBound, "upperBound must not be null");

		if (timeSeries.size() != lowerBound.size())
			throw new IllegalArgumentException("ValueUncertaintyRangePainter: time series have different sizes");
		if (timeSeries.size() != upperBound.size())
			throw new IllegalArgumentException("ValueUncertaintyRangePainter: time series have different sizes");

		this.lowerBound = lowerBound;
		this.upperBound = upperBound;
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (rectangle == null)
			return;

		lowerBoundPoints = mapToScreenPoints(lowerBound);
		upperBoundPoints = mapToScreenPoints(upperBound);
	}

	@Override
	public void draw(Graphics2D g2) {
		super.draw(g2);

		drawLowerBound(g2);
		drawUpperBound(g2);
	}

	protected abstract void drawUpperBound(Graphics2D g2);

	protected abstract void drawLowerBound(Graphics2D g2);

	public ShapeAttributes getLowerBoundShapeAttributes() {
		return lowerBoundShapeAttributes;
	}

	public void setLowerBoundShapeAttributes(ShapeAttributes lowerBoundShapeAttributes) {
		this.lowerBoundShapeAttributes = lowerBoundShapeAttributes;
	}

	public ShapeAttributes getUpperBoundShapeAttributes() {
		return upperBoundShapeAttributes;
	}

	public void setUpperBoundShapeAttributes(ShapeAttributes upperBoundShapeAttributes) {
		this.upperBoundShapeAttributes = upperBoundShapeAttributes;
	}
}
