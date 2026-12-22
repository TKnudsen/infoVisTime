package com.github.TKnudsen.infoVisTime.view.panels.univariate;

import java.awt.BasicStroke;
import java.awt.Paint;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.LineChartPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;

/**
 * A {@link TimeSeriesChart} hosting a single {@link LineChartPainter}.
 *
 * @since 2026
 */
public class LineChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private final LineChartPainter painter;

	public LineChart(ITimeSeries<? extends Double> timeSeries) {
		super();

		painter = new LineChartPainter(timeSeries);

		initializeXAxisPainter(timeSeries.getFirstTimestamp(), timeSeries.getLastTimestamp());
		double[] range = ViewTransformationTools.getObservedValueRange(List.of(timeSeries));
		initializeYAxisPainter(range[0], range[1]);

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
