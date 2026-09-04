package com.github.TKnudsen.infoVisTime.view.panels.bundle;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundleMultipleQuantilesMeanPainter;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesBundleRepresentantChart} hosting a single {@link
 * TimeSeriesBundleMultipleQuantilesMeanPainter} -- one quantile-mean band per
 * {@link ITimeSeriesMultivariate} in {@code timeSeriesBundles}, overlaid.
 *
 * @since 2026
 */
public class TimeSeriesBundleMultipleQuantilesMeanChart extends TimeSeriesBundleRepresentantChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	protected final TimeSeriesBundleMultipleQuantilesMeanPainter multipleQuantilesMeanPainter;

	public TimeSeriesBundleMultipleQuantilesMeanChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesMultivariate> timeSeriesBundles, List<Color> timeSeriesBundlesColors, double quantile) {
		this(new TimeSeriesBundleMultipleQuantilesMeanPainter(representant, timeSeriesBundles, timeSeriesBundlesColors,
				quantile), representant, flatten(timeSeriesBundles));
	}

	protected TimeSeriesBundleMultipleQuantilesMeanChart(TimeSeriesBundleMultipleQuantilesMeanPainter painter,
			ITimeSeriesUnivariate representant, List<ITimeSeriesUnivariate> flattenedBundle) {
		super(painter, representant, flattenedBundle);

		this.multipleQuantilesMeanPainter = painter;
	}

	/**
	 * The inherited axis-sizing rule needs a plain {@code List<ITimeSeriesUnivariate>}
	 * (a representant, or a bundle union) -- this class's own "bundle" is
	 * structured as several independent {@link ITimeSeriesMultivariate}s
	 * instead, so this flattens them into one list purely for that sizing call.
	 * Protected so {@link TimeSeriesBundleMultipleMinMaxMeanChart} can reuse it.
	 */
	protected static List<ITimeSeriesUnivariate> flatten(List<ITimeSeriesMultivariate> timeSeriesBundles) {
		List<ITimeSeriesUnivariate> flattened = new ArrayList<>();
		for (ITimeSeriesMultivariate tsmv : timeSeriesBundles)
			flattened.addAll(tsmv.getTimeSeriesList());
		return flattened;
	}
}
