package com.github.TKnudsen.infoVisTime.view.painters.univariate;

import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * A {@link HorizonGraphPainter} with negative layers folded onto the same
 * vertical space as positive ones (color alone, not position, distinguishes
 * sign) rather than growing into their own space below the origin. 1:1
 * replacement for TimeSeriesLib's {@code MirroredHorizonGraph}.
 * </p>
 *
 * <p>
 * Reference: Heer, J.; Kong, N. and Agrawala, M.: Sizing the Horizon: The
 * Effects of Chart Size and Layering on the Graphical Perception of Time
 * Series Visualizations. Proceedings of the SIGCHI Conference on Human
 * Factors in Computing Systems (CHI), ACM, 2009.
 * </p>
 *
 * @version 1.0 ported to infoVisTime in 2026
 * @since 2009
 */
public class MirroredHorizonGraphPainter extends HorizonGraphPainter {

	public MirroredHorizonGraphPainter(ITimeSeries<? extends Double> timeSeries) {
		this(timeSeries, TimeSeriesTools.getMean(timeSeries), 3);
	}

	public MirroredHorizonGraphPainter(ITimeSeries<? extends Double> timeSeries, double originValue,
			int layersCount) {
		super(timeSeries, originValue, layersCount, true);
	}
}
