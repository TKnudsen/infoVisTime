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

	/** Returns whether an observation is finite and is not the series' missing sentinel. */
	public static boolean isObservedValue(ITimeSeries<? extends Double> series, Double value) {
		return value != null && Double.isFinite(value)
				&& (series.getMissingValueIndicator() == null
						|| !MathFunctions.compareDoubles(value, series.getMissingValueIndicator()));
	}

	/** Returns observed bounds, falling back to [0, 1] if no finite observations exist. */
	public static double[] getObservedValueRange(Iterable<? extends ITimeSeries<? extends Double>> series) {
		double min = Double.POSITIVE_INFINITY;
		double max = Double.NEGATIVE_INFINITY;
		for (ITimeSeries<? extends Double> item : series)
			for (Double value : item.getValues())
				if (isObservedValue(item, value)) {
					min = Math.min(min, value);
					max = Math.max(max, value);
				}
		return min == Double.POSITIVE_INFINITY ? new double[] { 0, 1 } : new double[] { min, max };
	}

	/** Returns whether a mapped point can be rendered; non-finite points mark gaps. */
	public static boolean isFinitePoint(Point2D point) {
		return point != null && Double.isFinite(point.getX()) && Double.isFinite(point.getY());
	}

	/** Maps observations while retaining one non-finite gap marker per missing observation. */
	public static final void refreshScreenData(ITimeSeries<? extends Double> timeSeries,
			final List<Point2D> targetTimeSeriesScreenData, IPositionEncodingFunction xAxisMapping,
			IPositionEncodingFunction yAxisMapping) {
		targetTimeSeriesScreenData.clear();
		if (timeSeries == null)
			return;
		for (int i = 0; i < timeSeries.size(); i++) {
			Double value = timeSeries.getValue(i);
			double x = xAxisMapping.apply(timeSeries.getTimestamp(i));
			double y = isObservedValue(timeSeries, value) ? yAxisMapping.apply(value) : Double.NaN;
			targetTimeSeriesScreenData.add(new Point2D.Double(x, y));
		}
	}

	/** Maps a series without connecting observations across missing values. */
	public static final List<Point2D> calculateScreenData(ITimeSeries<? extends Double> timeSeries,
			IPositionEncodingFunction xAxisMapping, IPositionEncodingFunction yAxisMapping) {
		List<Point2D> points = new ArrayList<>();
		refreshScreenData(timeSeries, points, xAxisMapping, yAxisMapping);
		return points;
	}

	/** In-place counterpart of {@link #calculateScreenDataAggregation(List)}. */
	public static final void aggregateScreenData(final List<Point2D> points) {
		List<Point2D> aggregated = calculateScreenDataAggregation(points);
		points.clear();
		points.addAll(aggregated);
	}

	/**
	 * Averages consecutive points less than one pixel from the bucket's first X coordinate.
	 * Exact one-pixel boundaries start a new bucket. Gaps and each continuous run's original
	 * endpoints are retained, including when an entire run occupies less than one pixel.
	 */
	public static final List<Point2D> calculateScreenDataAggregation(final List<Point2D> points) {
		List<Point2D> result = new ArrayList<>();
		int start = 0;
		while (start < points.size()) {
			if (!isFinitePoint(points.get(start))) {
				result.add(points.get(start++));
				continue;
			}
			int end = start;
			while (end < points.size() && isFinitePoint(points.get(end)))
				end++;
			int resultStart = result.size();
			for (int i = start; i < end;) {
				Point2D first = points.get(i);
				double x = first.getX();
				double y = first.getY();
				int next = i + 1;
				while (next < end && Math.abs(points.get(next).getX() - first.getX()) < 1) {
					int count = next - i + 1;
					x += (points.get(next).getX() - x) / count;
					y += (points.get(next).getY() - y) / count;
					next++;
				}
				result.add(new Point2D.Double(x, y));
				i = next;
			}
			result.set(resultStart, points.get(start));
			if (end - start > 1 && result.size() - resultStart == 1)
				result.add(points.get(end - 1));
			else
				result.set(result.size() - 1, points.get(end - 1));
			start = end;
		}
		return result;
	}
}
