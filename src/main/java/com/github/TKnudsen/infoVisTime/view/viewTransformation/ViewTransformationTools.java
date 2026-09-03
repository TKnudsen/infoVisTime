package com.github.TKnudsen.infoVisTime.view.viewTransformation;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.ComplexDataObject.model.tools.MathFunctions;
import com.github.TKnudsen.infoVis.view.visualChannels.position.IPositionEncodingFunction;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * <p>
 * World-to-screen coordinate transformation for time series: maps a series'
 * (timestamp, value) pairs through x/y position encoding functions into
 * screen-space points, and collapses points that land on the same pixel
 * column in x (temporal) direction into a single representative point.
 * </p>
 *
 * @since 2016
 */
public class ViewTransformationTools {

	/**
	 * refreshes the screen coordinates for the time series given in world
	 * coordinates.
	 * 
	 * @param timeSeries
	 * @param targetTimeSeriesScreenData the object that stores the screen data
	 */
	public static final void refreshScreenData(ITimeSeries<? extends Double> timeSeries,
			final List<Point2D> targetTimeSeriesScreenData, IPositionEncodingFunction xAxisMapping,
			IPositionEncodingFunction yAxisMapping) {

		targetTimeSeriesScreenData.clear();

		if (timeSeries == null)
			return;

		for (int i = 0; i < timeSeries.size(); i++) {
			Long l = timeSeries.getTimestamp(i);
			Double d = timeSeries.getValue(i);

			if (Double.isNaN(d))
				continue;

			targetTimeSeriesScreenData.add(new Point2D.Double(xAxisMapping.apply(l), yAxisMapping.apply(d)));
		}
	}

	/**
	 * calculates the screen coordinates for the time series given in world
	 * coordinates.
	 * 
	 * @param timeSeries
	 * @param xAxisMapping
	 * @param yAxisMapping
	 */
	public static final List<Point2D> calculateScreenData(ITimeSeries<? extends Double> timeSeries,
			IPositionEncodingFunction xAxisMapping, IPositionEncodingFunction yAxisMapping) {

		List<Point2D> targetTimeSeriesScreenData = new ArrayList<>();

		if (timeSeries == null)
			return targetTimeSeriesScreenData;

		for (int i = 0; i < timeSeries.size(); i++) {
			Long l = timeSeries.getTimestamp(i);
			Double d = timeSeries.getValue(i);

			if (Double.isNaN(d))
				continue;

			targetTimeSeriesScreenData.add(new Point2D.Double(xAxisMapping.apply(l), yAxisMapping.apply(d)));
		}

		return targetTimeSeriesScreenData;
	}

	/**
	 * Aggregates points sharing the same pixel value in x-direction (temporal
	 * domain)
	 * 
	 * @param targetTimeSeriesScreenData
	 */
	public static final void aggregateScreenData(final List<Point2D> targetTimeSeriesScreenData) {

		int i = 0;

		List<Double> valuesX = null;
		List<Double> valuesY = null;

		while (i < targetTimeSeriesScreenData.size()) {
			if (valuesX == null) {
				// start new test series at a new x location
				valuesX = new ArrayList<>();
				valuesX.add(targetTimeSeriesScreenData.get(i).getX());
				valuesY = new ArrayList<>();
				valuesY.add(targetTimeSeriesScreenData.get(i).getY());
			} else if (valuesX.get(0) + 1 > targetTimeSeriesScreenData.get(i).getX()) {
				// add value to the current aggregation
				valuesX.add(targetTimeSeriesScreenData.get(i).getX());
				valuesY.add(targetTimeSeriesScreenData.get(i).getY());
			}

			if (i + 1 == targetTimeSeriesScreenData.size()
					|| valuesX.get(0) + 1 < targetTimeSeriesScreenData.get(i + 1).getX()) {

				// aggregation phase ended. check whether aggregation data is available
				if (valuesY.size() > 1) {
					// remove existing values, add aggregated value instead
					i -= (valuesX.size() - 1);
					for (int j = 0; j < valuesX.size(); j++)
						targetTimeSeriesScreenData.remove(i);

					double valueX = MathFunctions.getMean(valuesX);
					double valueY = MathFunctions.getMean(valuesY);
					targetTimeSeriesScreenData.add(i, new Point2D.Double(valueX, valueY));
				}

				// in any case: reset aggregation containers
				valuesX = null;
				valuesY = null;
			}

			i++;
		}
	}

	/**
	 * Aggregates points sharing the same pixel value in x-direction (temporal
	 * domain)
	 * 
	 * @param targetTimeSeriesScreenData
	 */
	public static final List<Point2D> calculateScreenDataAggregation(final List<Point2D> targetTimeSeriesScreenData) {

		List<Point2D> aggregatedScreenData = new ArrayList<>();

		int i = 0;

		List<Double> valuesX = null;
		List<Double> valuesY = null;

		while (i < targetTimeSeriesScreenData.size()) {
			if (valuesX == null) {
				// start new test series at a new x location
				valuesX = new ArrayList<>();
				valuesX.add(targetTimeSeriesScreenData.get(i).getX());
				valuesY = new ArrayList<>();
				valuesY.add(targetTimeSeriesScreenData.get(i).getY());
			} else if (valuesX.get(0) + 1 > targetTimeSeriesScreenData.get(i).getX()) {
				// add value to the current aggregation
				valuesX.add(targetTimeSeriesScreenData.get(i).getX());
				valuesY.add(targetTimeSeriesScreenData.get(i).getY());
			}

			if (i + 1 == targetTimeSeriesScreenData.size()
					|| valuesX.get(0) + 1 < targetTimeSeriesScreenData.get(i + 1).getX()) {

				// aggregation phase ended. check whether aggregation data is available
				if (valuesY.size() > 1) {
					double valueX = MathFunctions.getMean(valuesX);
					double valueY = MathFunctions.getMean(valuesY);
					aggregatedScreenData.add(new Point2D.Double(valueX, valueY));
				} else {
					aggregatedScreenData.add(targetTimeSeriesScreenData.get(i));
				}

				// in any case: reset aggregation containers
				valuesX = null;
				valuesY = null;
			}

			i++;
		}

		return aggregatedScreenData;
	}

}
