package com.github.TKnudsen.infoVisTime.view.panels.multivariate;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Paint;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.multivariate.StackedAreaChartPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * A {@link TimeSeriesChart} hosting a single {@link StackedAreaChartPainter}.
 * The y-axis floor is always 0 (the painter requires non-negative values, so
 * the stack always starts there); the ceiling is the painter's own
 * {@link StackedAreaChartPainter#getStackedMaxValue()} -- the true peak of
 * the full stack, not a looser bound derived from each series' own max.
 *
 * @since 2026
 */
public class StackedAreaChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private final StackedAreaChartPainter painter;

	public StackedAreaChart(List<ITimeSeriesUnivariate> timeSeriesBundle, List<Color> colors) {
		super();

		painter = new StackedAreaChartPainter(timeSeriesBundle, colors);

		initializeXAxisPainter(TimeSeriesTools.getMinStart(timeSeriesBundle),
				TimeSeriesTools.getMaxEnd(timeSeriesBundle));
		initializeYAxisPainter(0.0, painter.getStackedMaxValue());

		addChartPainter(painter, true, true);
	}

	public StackedAreaChart(ITimeSeriesMultivariate timeSeriesMultivariate, List<Color> colors) {
		this(timeSeriesMultivariate.getTimeSeriesList(), colors);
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
