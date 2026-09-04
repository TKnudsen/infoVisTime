package com.github.TKnudsen.infoVisTime.view.panels.bundle;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Paint;
import java.util.List;
import java.util.Map;

import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundlePainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * A {@link TimeSeriesChart} hosting a single {@link TimeSeriesBundlePainter}
 * -- one representant series with a supporting bundle of secondary series
 * drawn alongside it, composed as fills, not the sibling {@link
 * TimeSeriesBundleChart}'s N independent, individually selectable lines.
 * </p>
 *
 * <p>
 * Axis sizing follows the painter's own documented rule: when a representant
 * is given, the axes are sized to it alone (not the bundle union), matching
 * the original's rationale for not widening beyond the representant; only
 * without one are the axes sized to the bundle's own union range.
 * </p>
 *
 * @since 2026
 */
public class TimeSeriesBundleRepresentantChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	protected final TimeSeriesBundlePainter painter;

	public TimeSeriesBundleRepresentantChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		this(new TimeSeriesBundlePainter(representant, timeSeriesBundle), representant, timeSeriesBundle);
	}

	public TimeSeriesBundleRepresentantChart(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList());
	}

	protected TimeSeriesBundleRepresentantChart(TimeSeriesBundlePainter painter,
			ITimeSeriesUnivariate representant, List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super();

		this.painter = painter;

		initializeAxes(representant, timeSeriesBundle);

		addChartPainter(painter, true, true);
	}

	/** See this class' own Javadoc for the representant-vs-bundle sizing rule. */
	protected final void initializeAxes(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		if (representant != null) {
			initializeXAxisPainter(representant.getFirstTimestamp(), representant.getLastTimestamp());
			initializeYAxisPainter(TimeSeriesTools.getMinValue(representant), TimeSeriesTools.getMaxValue(representant));
		} else {
			initializeXAxisPainter(TimeSeriesBundlePainter.getFirstTimestampAcrossBundle(timeSeriesBundle),
					TimeSeriesBundlePainter.getLastTimestampAcrossBundle(timeSeriesBundle));
			initializeYAxisPainter(TimeSeriesBundlePainter.getMinValueAcrossBundle(timeSeriesBundle),
					TimeSeriesBundlePainter.getMaxValueAcrossBundle(timeSeriesBundle));
		}
	}

	@Override
	public void setPaint(Paint paint) {
		painter.setPaint(paint);
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		painter.setStroke(stroke);
	}

	public BasicStroke getStroke() {
		return painter.getStroke();
	}

	public void setDrawNaN(boolean drawNaN) {
		painter.setDrawNaN(drawNaN);
	}

	public void setFillTimeSeries(boolean fillTimeSeries) {
		painter.setFillTimeSeries(fillTimeSeries);
	}

	public void setFillTimeSeriesDrawPathLine(boolean fillTimeSeriesDrawPathLine) {
		painter.setFillTimeSeriesDrawPathLine(fillTimeSeriesDrawPathLine);
	}

	public void setFillPathColor(Color fillPathColor) {
		painter.setFillPathColor(fillPathColor);
	}

	public void addFillAttributes(FillAttributes fillAttributes) {
		painter.addFillAttributes(fillAttributes);
	}

	public Map<ITimeSeriesUnivariate, ShapeAttributes> getTimeSeriesBundleShapeAttributes() {
		return painter.getTimeSeriesBundleShapeAttributes();
	}

	public void setTimeSeriesShapeAttributes(ITimeSeriesUnivariate timeSeries, ShapeAttributes shapeAttributes) {
		painter.setTimeSeriesShapeAttributes(timeSeries, shapeAttributes);
	}

	public boolean setFillPathColor(ITimeSeriesUnivariate timeSeries, Color fillPathColor) {
		return painter.setFillPathColor(timeSeries, fillPathColor);
	}
}
