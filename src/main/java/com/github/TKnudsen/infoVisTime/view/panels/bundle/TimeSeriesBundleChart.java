package com.github.TKnudsen.infoVisTime.view.panels.bundle;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Paint;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainterWithPointSelection;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.infoVis.view.visualChannels.size.impl.SizeEncodingFunction;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * A {@link TimeSeriesChart} hosting one independent, individually selectable
 * {@link TimeSeriesPainterWithPointSelection} per series in a bundle -- not a
 * representant-plus-supporting-bundle composition with fills (see
 * {@link com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleRepresentantChart}
 * for that). No selection at the whole-chart level; see
 * {@link TimeSeriesBundleChartWithPointSelection}/
 * {@link TimeSeriesBundleChartWithSeriesSelection} for that.
 *
 * @since 2026
 */
public class TimeSeriesBundleChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 6382760084899142004L;

	protected Map<ITimeSeriesUnivariate, TimeSeriesPainter> timeSeriesViewTransformation;

	public TimeSeriesBundleChart(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super();

		Objects.requireNonNull(timeSeriesBundle, "timeSeriesBundle must not be null");

		if (timeSeriesBundle.stream().anyMatch(ts -> ts == null || ts.isEmpty()))
			throw new IllegalArgumentException("TimeSeriesBundleChart: time series must not be null or empty");

		initializeXAxisPainter(TimeSeriesTools.getMinStart(timeSeriesBundle),
				TimeSeriesTools.getMaxEnd(timeSeriesBundle));

		double[] valueRange = ViewTransformationTools.getObservedValueRange(timeSeriesBundle);
		initializeYAxisPainter(valueRange[0], valueRange[1]);

		initializeChartPainters(timeSeriesBundle);
	}

	protected void initializeChartPainters(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		timeSeriesViewTransformation = new IdentityHashMap<>();

		for (ITimeSeriesUnivariate ts : timeSeriesBundle) {
			TimeSeriesPainterWithPointSelection timeSeriesPainter = new TimeSeriesPainterWithPointSelection(ts);
			timeSeriesPainter.setSizeEncodingFunction(new SizeEncodingFunction<>(this));
			addChartPainter(timeSeriesPainter, true, true);
			timeSeriesViewTransformation.put(ts, timeSeriesPainter);
		}
	}

	@Override
	public void setPaint(Paint paint) {
		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			painter.setPaint(paint);
	}

	public boolean setPaint(ITimeSeriesUnivariate timeSeries, Paint paint) {
		if (!timeSeriesViewTransformation.containsKey(timeSeries))
			return false;
		timeSeriesViewTransformation.get(timeSeries).setPaint(paint);
		return true;
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			painter.setStroke(stroke);
	}

	public void setAxisPaintersColor(Color paint) {
		xAxisPainter.setPaint(paint);
		xAxisPainter.setFontColor(paint);
		yAxisPainter.setPaint(paint);
		yAxisPainter.setFontColor(paint);
	}

	public boolean setStroke(ITimeSeriesUnivariate timeSeries, BasicStroke stroke) {
		if (!timeSeriesViewTransformation.containsKey(timeSeries))
			return false;
		timeSeriesViewTransformation.get(timeSeries).setStroke(stroke);
		return true;
	}

	public boolean isUseSelectionColor() {
		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			return painter.isUseSelectionColor();
		return false;
	}

	public void setUseSelectionColor(boolean useSelectionColor) {
		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			painter.setUseSelectionColor(useSelectionColor);
	}

	public boolean setFillTimeSeries(ITimeSeriesUnivariate timeSeries, boolean fillTimeSeries) {
		if (!timeSeriesViewTransformation.containsKey(timeSeries))
			return false;
		timeSeriesViewTransformation.get(timeSeries).setFillTimeSeries(fillTimeSeries);
		return true;
	}

	public boolean setFillPathColor(ITimeSeriesUnivariate timeSeries, Color fillPathColor) {
		if (!timeSeriesViewTransformation.containsKey(timeSeries))
			return false;
		timeSeriesViewTransformation.get(timeSeries).setFillPathColor(fillPathColor);
		return true;
	}

	public boolean setFillLevel(ITimeSeriesUnivariate timeSeries, double fillLevelMin, double fillLevelMax) {
		if (!timeSeriesViewTransformation.containsKey(timeSeries))
			return false;
		timeSeriesViewTransformation.get(timeSeries).setFillLevel(fillLevelMin, fillLevelMax);
		return true;
	}

	public boolean addFillAttributes(ITimeSeriesUnivariate timeSeries, FillAttributes fillAttributes) {
		if (!timeSeriesViewTransformation.containsKey(timeSeries))
			return false;
		timeSeriesViewTransformation.get(timeSeries).addFillAttributes(fillAttributes);
		return true;
	}
}
