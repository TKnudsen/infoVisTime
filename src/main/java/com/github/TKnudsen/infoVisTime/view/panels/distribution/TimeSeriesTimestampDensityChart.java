package com.github.TKnudsen.infoVisTime.view.panels.distribution;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Paint;
import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.ComplexDataObject.model.tools.MathFunctions;
import com.github.TKnudsen.infoVis.view.painters.distribution1D.KernelDensityAreaPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;

/**
 * A {@link TimeSeriesChart} showing how bursty or sparse a time series'
 * sampling is over time -- x is genuinely time (unlike {@link
 * TimeSeriesDistributionCharts}, whose value-distribution chart has no time
 * axis), y is the density of observations at that time, from {@code
 * TimestampDensityCalculator} in the timeSeries project.
 *
 * @since 2026
 */
public class TimeSeriesTimestampDensityChart extends TimeSeriesChart {

	private static final long serialVersionUID = 1L;

	private final KernelDensityAreaPainter painter;

	public TimeSeriesTimestampDensityChart(List<Long> evaluationTimestamps, List<Double> density, Color fillColor) {
		super();

		if (evaluationTimestamps == null || evaluationTimestamps.isEmpty())
			throw new IllegalArgumentException(
					"TimeSeriesTimestampDensityChart: evaluationTimestamps must not be null or empty");

		List<Double> evaluationPoints = new ArrayList<>();
		for (Long timestamp : evaluationTimestamps)
			evaluationPoints.add(timestamp.doubleValue());

		painter = new KernelDensityAreaPainter(evaluationPoints, density, fillColor);

		long minTime = evaluationTimestamps.get(0);
		long maxTime = evaluationTimestamps.get(evaluationTimestamps.size() - 1);

		initializeXAxisPainter(minTime, maxTime);
		initializeYAxisPainter(0.0, MathFunctions.getMax(density));

		addChartPainter(painter, true, true);
	}

	@Override
	public void setPaint(Paint paint) {
		painter.setFillColor(paint);
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		painter.setStroke(stroke);
	}

}
