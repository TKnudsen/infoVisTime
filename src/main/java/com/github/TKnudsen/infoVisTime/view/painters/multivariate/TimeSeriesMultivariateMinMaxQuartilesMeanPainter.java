package com.github.TKnudsen.infoVisTime.view.painters.multivariate;

import java.util.List;

import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * <p>
 * A {@link TimeSeriesMultivariateQuantilesMeanPainter} pinned to
 * {@code borderQuantiles = 0} (min/mean/max as the 3-line band) with quartile
 * shading enabled -- requires five or more series in {@code timeSeriesBundle}
 * to draw min, max, and mean lines, plus the 25%/75% quartile area. 1:1
 * replacement for TimeSeriesLib's
 * {@code TimeSeriesMultivariateMinMaxQuartilesMeanPainter}.
 * </p>
 *
 * @version 1.0 ported to infoVisTime in 2026
 * @since 2016
 */
public class TimeSeriesMultivariateMinMaxQuartilesMeanPainter extends TimeSeriesMultivariateQuantilesMeanPainter {

	public TimeSeriesMultivariateMinMaxQuartilesMeanPainter(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(null, timeSeriesBundle, 0);

		setShowQuartiles(true);
	}

	public TimeSeriesMultivariateMinMaxQuartilesMeanPainter(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(representant, timeSeriesBundle, 0);

		setShowQuartiles(true);
	}

	public TimeSeriesMultivariateMinMaxQuartilesMeanPainter(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate) {
		super(representant, timeSeriesMultivariate, 0);

		setShowQuartiles(true);
	}
}
