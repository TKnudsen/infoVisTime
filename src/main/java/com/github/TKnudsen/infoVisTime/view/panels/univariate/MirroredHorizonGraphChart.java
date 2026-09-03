package com.github.TKnudsen.infoVisTime.view.panels.univariate;

import com.github.TKnudsen.infoVisTime.view.painters.univariate.MirroredHorizonGraphPainter;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * A {@link HorizonGraphChart} hosting a {@link MirroredHorizonGraphPainter}
 * instead of a plain {@link com.github.TKnudsen.infoVisTime.view.painters.univariate.HorizonGraphPainter}.
 *
 * @since 2026
 */
public class MirroredHorizonGraphChart extends HorizonGraphChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public MirroredHorizonGraphChart(ITimeSeries<? extends Double> timeSeries) {
		super(new MirroredHorizonGraphPainter(timeSeries), timeSeries);
	}

	public MirroredHorizonGraphChart(ITimeSeries<? extends Double> timeSeries, double originValue, int layersCount) {
		super(new MirroredHorizonGraphPainter(timeSeries, originValue, layersCount), timeSeries);
	}
}
