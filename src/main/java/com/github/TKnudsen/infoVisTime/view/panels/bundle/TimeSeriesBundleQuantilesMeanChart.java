package com.github.TKnudsen.infoVisTime.view.panels.multivariate;

import java.awt.Stroke;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.multivariate.TimeSeriesMultivariateQuantilesMeanPainter;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesMultivariatePainterChart} hosting a single
 * {@link TimeSeriesMultivariateQuantilesMeanPainter}.
 *
 * @since 2026
 */
public class TimeSeriesMultivariateQuantilesMeanChart extends TimeSeriesMultivariatePainterChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	protected final TimeSeriesMultivariateQuantilesMeanPainter quantilesMeanPainter;

	public TimeSeriesMultivariateQuantilesMeanChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle, double borderQuantiles) {
		this(new TimeSeriesMultivariateQuantilesMeanPainter(representant, timeSeriesBundle, borderQuantiles),
				representant, timeSeriesBundle);
	}

	public TimeSeriesMultivariateQuantilesMeanChart(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate, double borderQuantiles) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList(), borderQuantiles);
	}

	protected TimeSeriesMultivariateQuantilesMeanChart(TimeSeriesMultivariateQuantilesMeanPainter painter,
			ITimeSeriesUnivariate representant, List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(painter, representant, timeSeriesBundle);

		this.quantilesMeanPainter = painter;
	}

	public boolean isShowQuartiles() {
		return quantilesMeanPainter.isShowQuartiles();
	}

	public void setShowQuartiles(boolean showQuartiles) {
		quantilesMeanPainter.setShowQuartiles(showQuartiles);
	}

	public Stroke getMeanPaintStroke() {
		return quantilesMeanPainter.getMeanPaintStroke();
	}

	public void setMeanPaintStroke(Stroke meanPaintStroke) {
		quantilesMeanPainter.setMeanPaintStroke(meanPaintStroke);
	}
}
