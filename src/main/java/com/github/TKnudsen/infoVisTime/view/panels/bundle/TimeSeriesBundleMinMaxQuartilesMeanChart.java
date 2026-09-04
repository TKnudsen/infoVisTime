package com.github.TKnudsen.infoVisTime.view.panels.bundle;

import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundleMinMaxQuartilesMeanPainter;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesBundleQuantilesMeanChart} hosting a single
 * {@link TimeSeriesBundleMinMaxQuartilesMeanPainter}.
 *
 * @since 2026
 */
public class TimeSeriesBundleMinMaxQuartilesMeanChart extends TimeSeriesBundleQuantilesMeanChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public TimeSeriesBundleMinMaxQuartilesMeanChart(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(new TimeSeriesBundleMinMaxQuartilesMeanPainter(timeSeriesBundle), null, timeSeriesBundle);
	}

	public TimeSeriesBundleMinMaxQuartilesMeanChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(new TimeSeriesBundleMinMaxQuartilesMeanPainter(representant, timeSeriesBundle), representant,
				timeSeriesBundle);
	}

	public TimeSeriesBundleMinMaxQuartilesMeanChart(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList());
	}
}
