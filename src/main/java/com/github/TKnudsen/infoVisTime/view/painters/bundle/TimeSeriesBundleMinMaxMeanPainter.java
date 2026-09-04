package com.github.TKnudsen.infoVisTime.view.painters.bundle;

import java.util.List;

import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * <p>
 * A {@link TimeSeriesBundleQuantilesMeanPainter} pinned to
 * {@code borderQuantiles = 0} (min/mean/max as the 3-line band) with quartile
 * shading off -- the plain min/mean/max sibling of {@link
 * TimeSeriesBundleMinMaxQuartilesMeanPainter}, which draws the same band with
 * quartile shading on.
 * </p>
 *
 * @version 1.0
 * @since 2016
 */
public class TimeSeriesBundleMinMaxMeanPainter extends TimeSeriesBundleQuantilesMeanPainter {

	public TimeSeriesBundleMinMaxMeanPainter(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(representant, timeSeriesBundle, 0);

		setShowQuartiles(false);
	}

	public TimeSeriesBundleMinMaxMeanPainter(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		super(representant, timeSeriesMultivariate, 0);

		setShowQuartiles(false);
	}
}
