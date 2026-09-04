package com.github.TKnudsen.infoVisTime.view.panels.bundle;

import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundleMinMaxMeanPainter;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesBundleQuantilesMeanChart} hosting a single
 * {@link TimeSeriesBundleMinMaxMeanPainter}.
 *
 * @since 2026
 */
public class TimeSeriesBundleMinMaxMeanChart extends TimeSeriesBundleQuantilesMeanChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public TimeSeriesBundleMinMaxMeanChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(new TimeSeriesBundleMinMaxMeanPainter(representant, timeSeriesBundle), representant, timeSeriesBundle);
	}

	public TimeSeriesBundleMinMaxMeanChart(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList());
	}
}
