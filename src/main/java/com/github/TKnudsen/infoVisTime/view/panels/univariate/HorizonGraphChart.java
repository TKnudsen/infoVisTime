package com.github.TKnudsen.infoVisTime.view.panels.univariate;

import java.awt.BasicStroke;
import java.awt.Paint;
import java.util.List;

import com.github.TKnudsen.infoVis.view.visualChannels.color.colormaps.quantitative.AbstractColorMap1D;
import com.github.TKnudsen.infoVisTime.view.painters.univariate.HorizonGraphPainter;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;

/**
 * A {@link TimeSeriesChart} hosting a single {@link HorizonGraphPainter}.
 *
 * <p>
 * {@link #setPaint(Paint)} has no visible effect -- every layer's color
 * comes from {@link #setBipolarColorMap(AbstractColorMap1D)}, never from a
 * single overall paint (the painter never reads its own inherited
 * {@code color} field). {@link #setStroke(BasicStroke)} does apply -- every
 * layer's line shares the one inherited stroke.
 * </p>
 *
 * @since 2026
 */
public class HorizonGraphChart extends TimeSeriesChart {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	protected final HorizonGraphPainter painter;

	public HorizonGraphChart(ITimeSeries<? extends Double> timeSeries) {
		this(new HorizonGraphPainter(timeSeries), timeSeries);
	}

	public HorizonGraphChart(ITimeSeries<? extends Double> timeSeries, double originValue, int layersCount) {
		this(new HorizonGraphPainter(timeSeries, originValue, layersCount), timeSeries);
	}

	public HorizonGraphChart(ITimeSeries<? extends Double> timeSeries, double originValue, int layersCount,
			boolean mirrorNegatives) {
		this(new HorizonGraphPainter(timeSeries, originValue, layersCount, mirrorNegatives), timeSeries);
	}

	protected HorizonGraphChart(HorizonGraphPainter painter, ITimeSeries<? extends Double> timeSeries) {
		super();

		this.painter = painter;

		initializeXAxisPainter(timeSeries.getFirstTimestamp(), timeSeries.getLastTimestamp());
		double[] range = ViewTransformationTools.getObservedValueRange(List.of(timeSeries));
		initializeYAxisPainter(range[0], range[1]);

		addChartPainter(painter, true, true);
	}

	public void setOriginValue(double originValue) {
		painter.setOriginValue(originValue);
	}

	public void setLayersCount(int layersCount) {
		painter.setLayersCount(layersCount);
	}

	public void setBipolarColorMap(AbstractColorMap1D bipolarColorMap) {
		painter.setBipolarColorMap(bipolarColorMap);
	}

	@Override
	public void setPaint(Paint paint) {
		painter.setPaint(paint);
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		painter.setStroke(stroke);
	}
}
