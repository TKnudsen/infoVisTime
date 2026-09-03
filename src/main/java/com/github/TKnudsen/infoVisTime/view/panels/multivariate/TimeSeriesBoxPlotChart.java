package com.github.TKnudsen.infoVisTime.view.panels.multivariate;

import java.awt.BasicStroke;
import java.awt.Paint;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.multivariate.TimeSeriesBoxPlotPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesChart} hosting a single {@link TimeSeriesBoxPlotPainter}.
 *
 * @since 2026
 */
public class TimeSeriesBoxPlotChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private final TimeSeriesBoxPlotPainter painter;

	public TimeSeriesBoxPlotChart(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super();

		painter = new TimeSeriesBoxPlotPainter(timeSeriesBundle);

		initializeXAxisPainter(TimeSeriesBoxPlotPainter.getFirstTimestampAcrossBundle(timeSeriesBundle),
				TimeSeriesBoxPlotPainter.getLastTimestampAcrossBundle(timeSeriesBundle));
		initializeYAxisPainter(TimeSeriesBoxPlotPainter.getMinValueAcrossBundle(timeSeriesBundle),
				TimeSeriesBoxPlotPainter.getMaxValueAcrossBundle(timeSeriesBundle));

		addChartPainter(painter, true, true);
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
