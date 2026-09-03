package com.github.TKnudsen.infoVisTime.view.panels.multivariate;

import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.RectangularShape;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Function;

import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainterWithPointSelection;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter;
import com.github.TKnudsen.infoVis.view.interaction.IClickSelection;
import com.github.TKnudsen.infoVis.view.interaction.IRectangleSelection;
import com.github.TKnudsen.infoVis.view.interaction.ISelectionVisualizer;
import com.github.TKnudsen.infoVis.view.interaction.IShapeSelection;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * A {@link TimeSeriesMultivariateChart} with selection at the timestamp
 * granularity, aggregated across every series' own
 * {@link TimeSeriesPainterWithPointSelection}.
 *
 * @since 2026
 */
public class TimeSeriesMultivariateChartWithPointSelection extends TimeSeriesMultivariateChart
		implements IRectangleSelection<Long>, IShapeSelection<Long>, IClickSelection<Long>, ISelectionVisualizer<Long> {

	/**
	 *
	 */
	private static final long serialVersionUID = -7273395732755262504L;

	public TimeSeriesMultivariateChartWithPointSelection(List<ITimeSeriesUnivariate> timeSeriesBundle) {
		super(timeSeriesBundle);
	}

	public TimeSeriesMultivariateChartWithPointSelection(ITimeSeriesMultivariate timeSeries) {
		super(timeSeries.getTimeSeriesList());
	}

	@Override
	public List<Long> getElementsInRectangle(RectangularShape rectangle) {
		SortedSet<Long> selectedTimeStamps = new TreeSet<>();

		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			selectedTimeStamps.addAll(((TimeSeriesPainterWithPointSelection) painter).getElementsInRectangle(rectangle));

		return new ArrayList<>(selectedTimeStamps);
	}

	@Override
	public List<Long> getElementsInShape(Shape shape) {
		SortedSet<Long> selectedTimeStamps = new TreeSet<>();

		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			selectedTimeStamps.addAll(((TimeSeriesPainterWithPointSelection) painter).getElementsInShape(shape));

		return new ArrayList<>(selectedTimeStamps);
	}

	@Override
	public List<Long> getElementsAtPoint(Point p) {
		SortedSet<Long> selectedTimeStamps = new TreeSet<>();

		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			selectedTimeStamps.addAll(((TimeSeriesPainterWithPointSelection) painter).getElementsAtPoint(p));

		return new ArrayList<>(selectedTimeStamps);
	}

	@Override
	public void setSelectedFunction(Function<? super Long, Boolean> selectedFunction) {
		for (TimeSeriesPainter painter : timeSeriesViewTransformation.values())
			((TimeSeriesPainterWithPointSelection) painter).setSelectedFunction(selectedFunction);
	}

}
