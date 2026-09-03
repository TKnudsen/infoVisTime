package com.github.TKnudsen.infoVisTime.view.painters.multivariate;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter;
import com.github.TKnudsen.infoVisTime.view.tools.FillAreaTools;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * A {@link TimeSeriesPainter} for a main (representative) series accompanied
 * by an arbitrary bundle of secondary series drawn alongside it -- e.g. a
 * price series with several moving averages. 1:1 replacement for
 * TimeSeriesLib's {@code TimeSeriesMultivariatePainter}, with the differences
 * below.
 * </p>
 *
 * <p>
 * {@code representant} may be {@code null} (no single primary series, e.g.
 * several unrelated series charted together); a synthetic mean series is
 * then used internally purely so the base {@link TimeSeriesPainter} machinery
 * has something to initialize against, and is never drawn.
 * </p>
 *
 * <p>
 * <b>Real behavior differences from the original</b>, both consequences of
 * {@link TimeSeriesPainter} not owning an axis the way TimeSeriesLib's
 * axis-owning painters did:
 * <ul>
 * <li>Neither the representant nor the bundle auto-widens an axis this
 * painter doesn't own. Use {@link #getFirstTimestampAcrossBundle(List)} (and
 * its {@code Last}/{@code Min}/{@code Max} siblings) to size the enclosing
 * panel's axes yourself before constructing it -- when a representant is
 * present, size the axis to the representant alone (not the bundle union):
 * the original explicitly avoided widening beyond the representant, since
 * bundle series (e.g. moving averages) are typically cropped independently
 * and can differ from the representant by a few points, which would
 * otherwise leave a visible gap at the chart edge (see the original's own
 * note referencing {@code StockRSIChartPanelFactory
 * .createPriceChartWithMovingAverages}).</li>
 * <li>Draw order is fills-then-lines within each of the bundle and the
 * representant, but the representant's own optional fill band (rarely used;
 * off by default) now renders after the bundle's lines rather than before --
 * a minor z-order difference, a consequence of the representant's fill being
 * inseparable from its line/dot rendering in the base class's single
 * {@code drawChart} method (no separate fill-drawing hook exists any more).</li>
 * </ul>
 * </p>
 *
 * @version 1.0 ported to infoVisTime in 2026
 * @since 2016
 */
public class TimeSeriesMultivariatePainter extends TimeSeriesPainter {

	protected List<ITimeSeriesUnivariate> timeSeriesBundle;
	protected Map<ITimeSeriesUnivariate, List<Point2D>> timeSeriesBundlePoints;
	protected Map<ITimeSeriesUnivariate, ShapeAttributes> timeSeriesBundleShapeAttributes;
	protected Map<ITimeSeriesUnivariate, List<FillAttributes>> timeSeriesBundleFillAttributes;

	private final boolean drawRepresentant;

	public TimeSeriesMultivariatePainter(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(representant != null ? representant : TimeSeriesTools.getMeanTimeSeries(timeSeriesBundle));

		this.drawRepresentant = representant != null;
		this.timeSeriesBundle = timeSeriesBundle;

		initializeBundleShapeAndFillAttributes();
	}

	public TimeSeriesMultivariatePainter(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList());
	}

	protected void initializeBundleShapeAndFillAttributes() {
		timeSeriesBundleShapeAttributes = new LinkedHashMap<>();
		for (ITimeSeriesUnivariate ts : timeSeriesBundle)
			timeSeriesBundleShapeAttributes.put(ts, new ShapeAttributes(getPaint(), stroke));

		timeSeriesBundleFillAttributes = new LinkedHashMap<>();
		for (ITimeSeriesUnivariate ts : timeSeriesBundle)
			timeSeriesBundleFillAttributes.put(ts, new ArrayList<>(Arrays.asList(new FillAttributes())));
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (rectangle == null)
			return;

		timeSeriesBundlePoints = new LinkedHashMap<>();
		for (ITimeSeriesUnivariate ts : timeSeriesBundle) {
			List<Point2D> points = mapToScreenPoints(ts);
			timeSeriesBundlePoints.put(ts, points);

			for (FillAttributes fillAttributes : timeSeriesBundleFillAttributes.get(ts))
				FillAreaTools.updatePaths(fillAttributes, points, getChartRectangle(),
						getYPositionEncodingFunction().getMinWorldValue().doubleValue(),
						getYPositionEncodingFunction().getMaxWorldValue().doubleValue(),
						getYPositionEncodingFunction(), false);
		}
	}

	@Override
	public void drawChart(Graphics2D g2, boolean drawPath, boolean drawDots) {
		if (getChartRectangle() == null)
			return;

		if (timeSeriesBundlePoints != null)
			for (ITimeSeriesUnivariate ts : timeSeriesBundle)
				for (FillAttributes fillAttributes : timeSeriesBundleFillAttributes.get(ts))
					FillAreaTools.draw(g2, fillAttributes, false, null);

		if (timeSeriesBundlePoints != null)
			for (ITimeSeriesUnivariate ts : timeSeriesBundle) {
				ShapeAttributes shapeAttributes = timeSeriesBundleShapeAttributes.get(ts);
				drawScreenPoints(g2, timeSeriesBundlePoints.get(ts), shapeAttributes.getColor(),
						shapeAttributes.getStroke(), drawPath);
			}

		if (drawRepresentant)
			super.drawChart(g2, drawPath, drawDots);
	}

	@Override
	public void setColor(Color color) {
		super.setColor(color);

		if (timeSeriesBundleShapeAttributes != null)
			for (ShapeAttributes shapeAttributes : timeSeriesBundleShapeAttributes.values())
				shapeAttributes.setColor(color);
	}

	@Override
	public void setPaint(Paint paint) {
		super.setPaint(paint);

		if (timeSeriesBundleShapeAttributes != null)
			for (ShapeAttributes shapeAttributes : timeSeriesBundleShapeAttributes.values())
				shapeAttributes.setColor(paint);
	}

	public Map<ITimeSeriesUnivariate, ShapeAttributes> getTimeSeriesBundleShapeAttributes() {
		return timeSeriesBundleShapeAttributes;
	}

	public void setTimeSeriesShapeAttributes(ITimeSeriesUnivariate timeSeries, ShapeAttributes shapeAttributes) {
		this.timeSeriesBundleShapeAttributes.put(timeSeries, shapeAttributes);
	}

	/**
	 * Overrides the fill color of every {@link FillAttributes} band currently
	 * associated with {@code timeSeries} (e.g. to suppress its fill entirely by
	 * passing {@code null}) -- {@code timeSeries} must already be a key in
	 * {@link #timeSeriesBundleFillAttributes} (true for every series in
	 * {@link #timeSeriesBundle} once constructed).
	 *
	 * @return {@code false} if {@code timeSeries} has no fill attributes to
	 *         override (not a member of the bundle)
	 */
	public boolean setFillPathColor(ITimeSeriesUnivariate timeSeries, Color fillPathColor) {
		if (timeSeriesBundleFillAttributes == null || timeSeriesBundleFillAttributes.get(timeSeries) == null)
			return false;

		for (FillAttributes fillAttributes : timeSeriesBundleFillAttributes.get(timeSeries))
			fillAttributes.setFillPathColor(fillPathColor);

		return true;
	}

	/**
	 * The earliest timestamp across every series in {@code timeSeriesBundle} --
	 * use to size the enclosing panel's x-axis when there is no representant to
	 * size it to instead (see this class's own Javadoc).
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
