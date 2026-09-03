package com.github.TKnudsen.infoVisTime.view.painters;

import java.awt.Color;
import java.awt.Paint;

import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * <p>
 * A {@link TimeSeriesPainter} with its value-banded fill enabled by default
 * and kept in sync with the line color -- the "line chart with the area
 * beneath it filled in" variant. 1:1 replacement for TimeSeriesLib's
 * {@code AreaChart}.
 * </p>
 *
 * @version 2.0 revised in September 2026
 * @since 2017
 */
public class AreaChartPainter extends TimeSeriesPainter {

	public AreaChartPainter(ITimeSeries<? extends Double> timeSeries, Color fillColor) {
		super(timeSeries);

		setFillTimeSeries(true);
		setFillPathColor(fillColor);
	}

	@Override
	public void setColor(Color color) {
		super.setColor(color);

		setFillPathColor(color);
	}

	@Override
	public void setPaint(Paint colorPaint) {
		super.setPaint(colorPaint);

		if (colorPaint instanceof Color)
			setFillPathColor((Color) colorPaint);
	}
}
