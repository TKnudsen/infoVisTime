package com.github.TKnudsen.infoVisTime.view.panels.bundle;

import java.awt.Color;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundleMultipleMinMaxMeanPainter;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesBundleRepresentantChart} hosting a single {@link
 * TimeSeriesBundleMultipleMinMaxMeanPainter} -- one min/mean/max band per
 * {@link ITimeSeriesMultivariate} in {@code timeSeriesBundles}, overlaid.
 *
 * @since 2026
 */
public class TimeSeriesBundleMultipleMinMaxMeanChart extends TimeSeriesBundleMultipleQuantilesMeanChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public TimeSeriesBundleMultipleMinMaxMeanChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesMultivariate> timeSeriesBundles, List<Color> timeSeriesBundlesColors) {
		super(new TimeSeriesBundleMultipleMinMaxMeanPainter(representant, timeSeriesBundles, timeSeriesBundlesColors),
				representant, flatten(timeSeriesBundles));
	}
}
