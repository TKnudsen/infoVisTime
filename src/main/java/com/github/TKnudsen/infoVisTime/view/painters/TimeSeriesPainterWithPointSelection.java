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
 * {@link TimeSeriesPainter} with selection at the individual timestamp
 * granularity: selectable elements are the series' own points ({@code Long}
 * timestamps).
 * </p>
 *
 * @version 1.06
 * @since 2016
 */
public class TimeSeriesPainterWithPointSelection extends TimeSeriesPainter
		implements IRectangleSelection<Long>, IShapeSelection<Long>, IClickSelection<Long>, ISelectionVisualizer<Long> {

	public TimeSeriesPainterWithPointSelection(ITimeSeries<? extends Double> timeSeries) {
		super(timeSeries);
	}

	@Override
	public List<Long> getElementsInRectangle(RectangularShape rectangle) {
		return getElementsInShape(rectangle);
	}

	@Override
	public List<Long> getElementsInShape(Shape shape) {
		List<Long> elements = new ArrayList<>();

		if (shape == null)
			return elements;

		if (timeSeries == null)
			return elements;

		// iteration over indices is less expensive than over time stamps
		for (int i = 0; i < timeSeries.size(); i++)
			if (ViewTransformationTools.isObservedValue(timeSeries, timeSeries.getValue(i))
					&& shape.contains(getXPixelValue(timeSeries.getTimestamp(i)), getYPixelValue(timeSeries.getValue(i))))
				elements.add(timeSeries.getTimestamp(i));

		return elements;
	}

	@Override
	public List<Long> getElementsAtPoint(Point p) {
		List<Long> elements = new ArrayList<>();

		if (p == null)
			return elements;

		double radius = TimeSeriesPainter.calculatePointSize(getChartRectangle().getWidth(), getChartRectangle().getHeight());
		Ellipse2D circle = new Ellipse2D.Double();
		circle.setFrameFromCenter(p.getX(), p.getY(), p.getX() + radius, p.getY() + radius);

		return getElementsInRectangle(circle);

	}

	@Override
	public void setSelectedFunction(Function<? super Long, Boolean> selectedFunction) {
		super.setSelectedFunctionLong(selectedFunction);
	}
}
