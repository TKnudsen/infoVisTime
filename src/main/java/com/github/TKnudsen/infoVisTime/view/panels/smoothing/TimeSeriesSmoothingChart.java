package com.github.TKnudsen.infoVisTime.view.panels.smoothing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Paint;

import com.github.TKnudsen.infoVisTime.view.painters.smoothing.TimeSeriesSmoothingPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesGaussianSmoother;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * A {@link TimeSeriesChart} hosting a single {@link
 * TimeSeriesSmoothingPainter}. Runs {@link TimeSeriesGaussianSmoother}
 * itself, so callers only need to supply the raw series and a bandwidth.
 *
 * @since 2026
 */
public class TimeSeriesSmoothingChart extends TimeSeriesChart {

	private static final long serialVersionUID = 1L;

	private final TimeSeriesSmoothingPainter painter;

	public TimeSeriesSmoothingChart(ITimeSeriesUnivariate raw, double bandwidth, Color rawColor, Color smoothedColor) {
		super();

		TimeSeriesGaussianSmoother smoother = new TimeSeriesGaussianSmoother(bandwidth);
		ITimeSeriesUnivariate smoothed = smoother.smooth(raw);

		painter = new TimeSeriesSmoothingPainter(raw, smoothed, rawColor, smoothedColor);

		initializeXAxisPainter(raw.getFirstTimestamp(), raw.getLastTimestamp());
		initializeYAxisPainter(TimeSeriesTools.getMinValue(raw), TimeSeriesTools.getMaxValue(raw));

		addChartPainter(painter, true, true);
	}

	@Override
	public void setPaint(Paint paint) {
		if (paint instanceof Color)
			painter.getSmoothedPainter().setColor((Color) paint);
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		painter.getSmoothedPainter().setStroke(stroke);
	}

	public TimeSeriesSmoothingPainter getPainter() {
		return painter;
	}

}
