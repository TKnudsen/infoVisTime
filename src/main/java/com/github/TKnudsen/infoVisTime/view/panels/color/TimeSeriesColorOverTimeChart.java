package com.github.TKnudsen.infoVisTime.view.panels.color;

import java.awt.BasicStroke;
import java.awt.Paint;
import java.util.List;
import java.util.function.Function;

import com.github.TKnudsen.infoVisTime.view.painters.color.TimeSeriesColorOverTimePainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;

/**
 * A {@link TimeSeriesChart} hosting a single {@link
 * TimeSeriesColorOverTimePainter}. No Y-axis meaning -- the painter only
 * encodes time (X) and paint, so the Y-axis is hidden.
 *
 * @since 2026
 */
public class TimeSeriesColorOverTimeChart extends TimeSeriesChart {

	private static final long serialVersionUID = 1L;

	private final TimeSeriesColorOverTimePainter painter;

	public TimeSeriesColorOverTimeChart(List<Long> timeStamps, Function<? super Long, ? extends Paint> colorMapping) {
		super();

		painter = new TimeSeriesColorOverTimePainter(timeStamps, colorMapping);

		initializeXAxisPainter(painter.getMinTime(), painter.getMaxTime());
		initializeYAxisPainter(0.0, 1.0);
		setDrawYAxis(false);

		addChartPainter(painter, true, false);
	}

	public TimeSeriesColorOverTimeChart(List<Long> timeStamps, Long minTime, Long maxTime,
			Function<? super Long, ? extends Paint> colorMapping) {
		super();

		painter = new TimeSeriesColorOverTimePainter(timeStamps, minTime, maxTime, colorMapping);

		initializeXAxisPainter(minTime, maxTime);
		initializeYAxisPainter(0.0, 1.0);
		setDrawYAxis(false);

		addChartPainter(painter, true, false);
	}

	@Override
	public void setPaint(Paint paint) {
		// no-op: per-timestamp paint comes from the color mapping, not a single chart paint
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		// no-op: this painter draws plain lines, not a styled stroke
	}

}
