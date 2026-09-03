package com.github.TKnudsen.infoVisTime.view.painters;

import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * <p>
 * {@link TimeSeriesPainter} already draws a connected line by default --
 * this class exists so "a line chart" has its own name to construct and
 * refer to, matching {@link AreaChartPainter}'s standing as a named chart
 * type. 1:1 replacement for TimeSeriesLib's {@code LineChartTimeSeriesPainter}.
 * </p>
 *
 * @version 1.1 revised in September 2026
 * @since 2009
 */
public class LineChartPainter extends TimeSeriesPainter {

	public LineChartPainter(ITimeSeries<? extends Double> timeSeries) {
		super(timeSeries);
	}
}
