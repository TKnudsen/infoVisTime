package com.github.TKnudsen.infoVisTime.view.panels.uncertainty;

import com.github.TKnudsen.infoVisTime.view.painters.uncertainty.LineChartValueUncertaintyRangePainter;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * A {@link ValueUncertaintyRangeChart} hosting a single
 * {@link LineChartValueUncertaintyRangePainter}.
 *
 * @since 2026
 */
public class LineChartValueUncertaintyRangeChart extends ValueUncertaintyRangeChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public LineChartValueUncertaintyRangeChart(ITimeSeries<? extends Double> timeSeries,
			ITimeSeries<? extends Double> lowerBound, ITimeSeries<? extends Double> upperBound) {
		super(new LineChartValueUncertaintyRangePainter(timeSeries, lowerBound, upperBound), timeSeries, lowerBound,
				upperBound);
	}
}
