package com.github.TKnudsen.infoVisTime.view.panels.univariate;

import java.awt.BasicStroke;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.RectangularShape;
import java.util.List;
import java.util.function.Function;

import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;
import com.github.TKnudsen.infoVisTime.view.interfaces.IVisualAggregationX;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainterWithPointSelection;
import com.github.TKnudsen.infoVisTime.view.panels.TimeSeriesChart;
import com.github.TKnudsen.infoVisTime.view.painters.axis.TimeAxisTools;
import com.github.TKnudsen.infoVis.view.interaction.IClickSelection;
import com.github.TKnudsen.infoVis.view.interaction.IRectangleSelection;
import com.github.TKnudsen.infoVis.view.interaction.ISelectionVisualizer;
import com.github.TKnudsen.infoVis.view.interaction.IShapeSelection;
import com.github.TKnudsen.infoVis.view.visualChannels.position.IPositionEncodingFunction;
import com.github.TKnudsen.infoVis.view.visualChannels.position.x.IXPositionEncoding;
import com.github.TKnudsen.infoVis.view.visualChannels.position.y.IYPositionEncoding;
import com.github.TKnudsen.infoVis.view.visualChannels.size.impl.SizeEncodingFunction;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * A {@link TimeSeriesChart} hosting a single
 * {@link TimeSeriesPainterWithPointSelection} -- the standard, ready-to-use
 * panel for one univariate series with point-level selection.
 *
 * @since 2026
 */
public class TimeSeriesUnivariateChart extends TimeSeriesChart
		implements IXPositionEncoding, IVisualAggregationX, IYPositionEncoding, IRectangleSelection<Long>,
		IShapeSelection<Long>, IClickSelection<Long>, ISelectionVisualizer<Long> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 9096000510149539409L;

	private TimeSeriesPainterWithPointSelection timeSeriesPainter;

	public TimeSeriesUnivariateChart(ITimeSeries<? extends Double> timeSeries) {
		super();

		timeSeriesPainter = new TimeSeriesPainterWithPointSelection(timeSeries);
		timeSeriesPainter.setSizeEncodingFunction(new SizeEncodingFunction<>(this));

		initializeXAxisPainter(timeSeries.getFirstTimestamp(), timeSeries.getLastTimestamp());
		double[] valueRange = ViewTransformationTools.getObservedValueRange(List.of(timeSeries));
		initializeYAxisPainter(valueRange[0], valueRange[1]);

		// registers the x-axis and y-axis mappings
		addChartPainter(timeSeriesPainter, true, true);
	}

	@Override
	public void initializeXAxisPainter(Long min, Long max) {
		setXAxisPainter(TimeAxisTools.createTimeAxisPainter(min, max));
	}

	@Override
	public List<Long> getElementsInRectangle(RectangularShape rectangle) {
		return this.timeSeriesPainter.getElementsInRectangle(rectangle);
	}

	@Override
	public List<Long> getElementsInShape(Shape shape) {
		return this.timeSeriesPainter.getElementsInShape(shape);
	}

	@Override
	public List<Long> getElementsAtPoint(Point p) {
		return this.timeSeriesPainter.getElementsAtPoint(p);
	}

	@Override
	public void setSelectedFunction(Function<? super Long, Boolean> selectedFunction) {
		this.timeSeriesPainter.setSelectedFunction(selectedFunction);
	}

	@Override
	public void setPaint(Paint paint) {
		this.timeSeriesPainter.setPaint(paint);
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		this.timeSeriesPainter.setStroke(stroke);
	}

	@Override
	public void setXPositionEncodingFunction(IPositionEncodingFunction xPositionEncodingFunction) {
		this.timeSeriesPainter.setXPositionEncodingFunction(xPositionEncodingFunction);
	}

	@Override
	public void setYPositionEncodingFunction(IPositionEncodingFunction yPositionEncodingFunction) {
		this.timeSeriesPainter.setYPositionEncodingFunction(yPositionEncodingFunction);
	}

	@Override
	public boolean isEnableVisualAggregationX() {
		return this.timeSeriesPainter.isEnableVisualAggregationX();
	}

	@Override
	public void setEnableVisualAggregationX(boolean enableVisualAggregationX) {
		this.timeSeriesPainter.setEnableVisualAggregationX(enableVisualAggregationX);
	}
}
