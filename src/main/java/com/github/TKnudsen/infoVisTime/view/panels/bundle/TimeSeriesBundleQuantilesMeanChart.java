package com.github.TKnudsen.infoVisTime.view.panels.bundle;

import java.awt.Stroke;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.bundle.TimeSeriesBundleQuantilesMeanPainter;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesBundleRepresentantChart} hosting a single
 * {@link TimeSeriesBundleQuantilesMeanPainter}.
 *
 * @since 2026
 */
public class TimeSeriesBundleQuantilesMeanChart extends TimeSeriesBundleRepresentantChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	protected final TimeSeriesBundleQuantilesMeanPainter quantilesMeanPainter;

	public TimeSeriesBundleQuantilesMeanChart(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle, double borderQuantiles) {
		this(new TimeSeriesBundleQuantilesMeanPainter(representant, timeSeriesBundle, borderQuantiles),
				representant, timeSeriesBundle);
	}

	public TimeSeriesBundleQuantilesMeanChart(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate, double borderQuantiles) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList(), borderQuantiles);
	}

	protected TimeSeriesBundleQuantilesMeanChart(TimeSeriesBundleQuantilesMeanPainter painter,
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

	public boolean isShowBorderLines() {
		return quantilesMeanPainter.isShowBorderLines();
	}

	public void setShowBorderLines(boolean showBorderLines) {
		quantilesMeanPainter.setShowBorderLines(showBorderLines);
	}

	public Stroke getMeanPaintStroke() {
		return quantilesMeanPainter.getMeanPaintStroke();
	}

	public void setMeanPaintStroke(Stroke meanPaintStroke) {
		quantilesMeanPainter.setMeanPaintStroke(meanPaintStroke);
	}
}
