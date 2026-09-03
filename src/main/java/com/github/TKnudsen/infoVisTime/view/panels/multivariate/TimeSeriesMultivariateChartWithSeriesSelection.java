package com.github.TKnudsen.infoVisTime.view.panels.multivariate;

import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.RectangularShape;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainterWithSeriesSelection;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter;
import com.github.TKnudsen.infoVis.view.interaction.IClickSelection;
import com.github.TKnudsen.infoVis.view.interaction.IRectangleSelection;
import com.github.TKnudsen.infoVis.view.interaction.ISelectionVisualizer;
import com.github.TKnudsen.infoVis.view.interaction.IShapeSelection;
import com.github.TKnudsen.infoVis.view.visualChannels.size.impl.SizeEncodingFunction;
import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesMultivariateChart} with selection at the whole-series
 * granularity -- the selectable element is a series itself, not a timestamp
 * within one (see {@link TimeSeriesMultivariateChartWithPointSelection} for
 * that instead). Replaces the base class's per-series
 * {@code TimeSeriesPainterWithPointSelection} with
 * {@link TimeSeriesPainterWithSeriesSelection}.
 *
 * @since 2026
 */
public class TimeSeriesMultivariateChartWithSeriesSelection extends TimeSeriesMultivariateChart
		implements IRectangleSelection<ITimeSeries<? extends Double>>, IShapeSelection<ITimeSeries<? extends Double>>,
		IClickSelection<ITimeSeries<? extends Double>>, ISelectionVisualizer<ITimeSeries<? extends Double>> {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7273395732755262504L;

	public TimeSeriesMultivariateChartWithSeriesSelection(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(timeSeriesBundle);
	}

	@Override
	protected void initializeChartPainters(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		timeSeriesViewTransformation = new HashMap<>();

		for (ITimeSeriesUnivariate ts : timeSeriesBundle) {
			TimeSeriesPainterWithSeriesSelection timeSeriesPainter = new TimeSeriesPainterWithSeriesSelection(
					ts);
			timeSeriesPainter.setSizeEncodingFunction(new SizeEncodingFunction<>(this));

			// registers the x-axis and y-axis mappings
			addChartPainter(timeSeriesPainter, true, true);

			timeSeriesViewTransformation.put(ts, timeSeriesPainter);
		}
	}

	@Override
	public List<ITimeSeries<? extends Double>> getElementsInRectangle(RectangularShape rectangle) {
		Set<ITimeSeries<? extends Double>> selectedTimeStamps = new HashSet<>();

		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			selectedTimeStamps
					.addAll(((TimeSeriesPainterWithSeriesSelection) painter).getElementsInRectangle(rectangle));

		return new ArrayList<>(selectedTimeStamps);
	}

	@Override
	public List<ITimeSeries<? extends Double>> getElementsInShape(Shape shape) {
		Set<ITimeSeries<? extends Double>> selectedTimeStamps = new HashSet<>();

		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			selectedTimeStamps
					.addAll(((TimeSeriesPainterWithSeriesSelection) painter).getElementsInShape(shape));

		return new ArrayList<>(selectedTimeStamps);
	}

	@Override
	public List<ITimeSeries<? extends Double>> getElementsAtPoint(Point p) {
		Set<ITimeSeries<? extends Double>> selectedTimeStamps = new HashSet<>();

		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			selectedTimeStamps.addAll(((TimeSeriesPainterWithSeriesSelection) painter).getElementsAtPoint(p));

		return new ArrayList<>(selectedTimeStamps);
	}

	@Override
	public void setSelectedFunction(Function<? super ITimeSeries<? extends Double>, Boolean> selectedFunction) {
		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			((TimeSeriesPainterWithSeriesSelection) painter).setSelectedFunction(selectedFunction);
	}

}
