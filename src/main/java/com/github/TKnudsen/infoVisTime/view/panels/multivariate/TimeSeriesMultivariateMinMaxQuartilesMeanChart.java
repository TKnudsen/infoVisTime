package com.github.TKnudsen.infoVisTime.view.panels.multivariate;

import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.multivariate.TimeSeriesMultivariateMinMaxQuartilesMeanPainter;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesMultivariateQuantilesMeanChart} hosting a single
 * {@link TimeSeriesMultivariateMinMaxQuartilesMeanPainter}.
 *
 * @since 2026
 */
public class TimeSeriesMultivariateMinMaxQuartilesMeanChart extends TimeSeriesMultivariateQuantilesMeanChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public TimeSeriesMultivariateMinMaxQuartilesMeanChart(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(new TimeSeriesMultivariateMinMaxQuartilesMeanPainter(timeSeriesBundle), null, timeSeriesBundle);
	}

	public TimeSeriesMultivariateMinMaxQuartilesMeanChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(new TimeSeriesMultivariateMinMaxQuartilesMeanPainter(representant, timeSeriesBundle), representant,
				timeSeriesBundle);
	}

	public TimeSeriesMultivariateMinMaxQuartilesMeanChart(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList());
	}
}
