package com.github.TKnudsen.infoVisTime.view.panels.multivariate;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Paint;
import java.util.List;
import java.util.Map;

import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.painters.multivariate.TimeSeriesMultivariatePainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * A {@link TimeSeriesChart} hosting a single {@link TimeSeriesMultivariatePainter}.
 * Named {@code ...PainterChart}, not the shorter {@code TimeSeriesMultivariateChart}
 * one might expect, because that name is already taken by an unrelated,
 * pre-existing panel that draws one independent, individually selectable line
 * per series in a bundle -- not a representant-plus-supporting-bundle
 * composition with fills.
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
public class TimeSeriesMultivariatePainterChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	protected final TimeSeriesMultivariatePainter painter;

	public TimeSeriesMultivariatePainterChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		this(new TimeSeriesMultivariatePainter(representant, timeSeriesBundle), representant, timeSeriesBundle);
	}

	public TimeSeriesMultivariatePainterChart(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList());
	}

	protected TimeSeriesMultivariatePainterChart(TimeSeriesMultivariatePainter painter,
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
			initializeXAxisPainter(TimeSeriesMultivariatePainter.getFirstTimestampAcrossBundle(timeSeriesBundle),
					TimeSeriesMultivariatePainter.getLastTimestampAcrossBundle(timeSeriesBundle));
			initializeYAxisPainter(TimeSeriesMultivariatePainter.getMinValueAcrossBundle(timeSeriesBundle),
					TimeSeriesMultivariatePainter.getMaxValueAcrossBundle(timeSeriesBundle));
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
