package com.github.TKnudsen.infoVisTime.view.panels.univariate;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Paint;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.AreaChartPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;

/**
 * A {@link TimeSeriesChart} hosting a single {@link AreaChartPainter}.
 *
 * @since 2026
 */
public class AreaChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private final AreaChartPainter painter;

	public AreaChart(ITimeSeries<? extends Double> timeSeries, Color fillColor) {
		super();

		painter = new AreaChartPainter(timeSeries, fillColor);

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

	/** The value the fill is drawn down (or up) to, instead of the chart floor. */
	public void setFillLevelMin(double fillLevelMin) {
		painter.setFillLevelMin(fillLevelMin);
	}
}
