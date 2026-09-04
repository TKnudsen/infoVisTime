package com.github.TKnudsen.infoVisTime.view.painters.bundle;

import java.awt.Color;
import java.util.List;

import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * <p>
 * A {@link TimeSeriesBundleMultipleQuantilesMeanPainter} pinned to
 * {@code quantile = 0.0} (min/mean/max per sub-bundle instead of an
 * arbitrary quantile pair) -- the multi-bundle counterpart to {@link
 * TimeSeriesBundleMinMaxMeanPainter}, the same way {@link
 * TimeSeriesBundleMultipleQuantilesMeanPainter} is the multi-bundle
 * counterpart to {@link TimeSeriesBundleQuantilesMeanPainter}.
 * </p>
 *
 * @version 1.0
 * @since 2016
 */
public class TimeSeriesBundleMultipleMinMaxMeanPainter extends TimeSeriesBundleMultipleQuantilesMeanPainter {

	public TimeSeriesBundleMultipleMinMaxMeanPainter(ITimeSeriesUnivariate representant,
			List<ITimeSeriesMultivariate> timeSeriesBundles, List<Color> timeSeriesBundlesColors) {
		super(representant, timeSeriesBundles, timeSeriesBundlesColors, 0.0);
	}
}
