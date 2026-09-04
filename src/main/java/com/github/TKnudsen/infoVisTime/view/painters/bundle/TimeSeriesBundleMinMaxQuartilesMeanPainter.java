package com.github.TKnudsen.infoVisTime.view.painters.bundle;

import java.util.List;

import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * <p>
 * A {@link TimeSeriesBundleQuantilesMeanPainter} pinned to
 * {@code borderQuantiles = 0} (min/mean/max as the 3-line band) with quartile
 * shading enabled -- requires five or more series in {@code timeSeriesBundle}
 * to draw min, max, and mean lines, plus the 25%/75% quartile area.
 * </p>
 *
 * @version 1.1 revised in September 2026
 * @since 2016
 */
public class TimeSeriesBundleMinMaxQuartilesMeanPainter extends TimeSeriesBundleQuantilesMeanPainter {

	public TimeSeriesBundleMinMaxQuartilesMeanPainter(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(null, timeSeriesBundle, 0);

		setShowQuartiles(true);
	}

	public TimeSeriesBundleMinMaxQuartilesMeanPainter(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(representant, timeSeriesBundle, 0);

		setShowQuartiles(true);
	}

	public TimeSeriesBundleMinMaxQuartilesMeanPainter(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		super(representant, timeSeriesMultivariate, 0);

		setShowQuartiles(true);
	}
}
