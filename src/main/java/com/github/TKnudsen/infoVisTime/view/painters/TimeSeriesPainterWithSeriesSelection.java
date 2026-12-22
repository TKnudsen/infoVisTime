package com.github.TKnudsen.infoVisTime.view.painters;

import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RectangularShape;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;
import com.github.TKnudsen.infoVis.view.interaction.IClickSelection;
import com.github.TKnudsen.infoVis.view.interaction.IRectangleSelection;
import com.github.TKnudsen.infoVis.view.interaction.ISelectionVisualizer;
import com.github.TKnudsen.infoVis.view.interaction.IShapeSelection;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * <p>
 * {@link TimeSeriesPainter} with selection at the whole-series granularity:
 * the selectable element is the series itself, e.g. when this painter is one
 * of several drawn together in a bundle and the user picks which series to
 * highlight.
 * </p>
 *
 * @version 1.06
 * @since 2016
 */
public class TimeSeriesPainterWithSeriesSelection extends TimeSeriesPainter
		implements IRectangleSelection<ITimeSeries<? extends Double>>, IShapeSelection<ITimeSeries<? extends Double>>,
		IClickSelection<ITimeSeries<? extends Double>>, ISelectionVisualizer<ITimeSeries<? extends Double>> {

	public TimeSeriesPainterWithSeriesSelection(ITimeSeries<? extends Double> timeSeries) {
		super(timeSeries);
	}

	@Override
	public List<ITimeSeries<? extends Double>> getElementsInRectangle(RectangularShape rectangle) {
		return getElementsInShape(rectangle);
	}

	@Override
	public List<ITimeSeries<? extends Double>> getElementsInShape(Shape shape) {
		List<ITimeSeries<? extends Double>> elements = new ArrayList<>();

		if (shape == null)
			return elements;

		if (timeSeries == null)
			return elements;

		// iteration over indices is less expensive than over time stamps
		for (int i = 0; i < timeSeries.size(); i++)
			if (ViewTransformationTools.isObservedValue(timeSeries, timeSeries.getValue(i))
					&& shape.contains(getXPixelValue(timeSeries.getTimestamp(i)), getYPixelValue(timeSeries.getValue(i)))) {
				elements.add(timeSeries);
				break;
			}

		return elements;
	}

	@Override
	public List<ITimeSeries<? extends Double>> getElementsAtPoint(Point p) {
		List<ITimeSeries<? extends Double>> elements = new ArrayList<>();

		if (p == null)
			return elements;

		double radius = TimeSeriesPainter.calculatePointSize(getChartRectangle().getWidth(), getChartRectangle().getHeight());
		Ellipse2D circle = new Ellipse2D.Double();
		circle.setFrameFromCenter(p.getX(), p.getY(), p.getX() + radius, p.getY() + radius);

		return getElementsInRectangle(circle);
	}

	@Override
	public void setSelectedFunction(Function<? super ITimeSeries<? extends Double>, Boolean> selectedFunction) {
		Function<Long, Boolean> selectedFunctionLong = new Function<Long, Boolean>() {

			@Override
			public Boolean apply(Long t) {
				if (selectedFunction.apply(timeSeries))
					return true;
				return false;
			};
		};

		super.setSelectedFunctionLong(selectedFunctionLong);
	}

}
