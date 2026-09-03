package com.github.TKnudsen.infoVisTime.view.painters.multivariate;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.tools.AreaFillPathTools;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * A {@link TimeSeriesMultivariatePainter} that draws {@code timeSeriesBundle}
 * as a stacked area chart: every original series' own line is replaced by its
 * cumulative sum with every series before it, so the band between two
 * consecutive cumulative lines visually represents one original series'
 * value, stacked on top of the ones before it. 1:1 replacement for
 * TimeSeriesLib's {@code StackedAreaLineChartPainter}.
 * </p>
 *
 * <p>
 * Integrity criterion (unchanged): every value across the bundle must be
 * non-negative -- a stack only makes sense when every band contributes a
 * non-negative height.
 * </p>
 *
 * <p>
 * One difference from the original: {@code isFillAreas()}/{@code
 * setFillAreas(boolean)} are dropped. The original needed them because its
 * base class gated bundle-fill rendering behind a single {@code
 * fillTimeSeries} switch; {@link TimeSeriesMultivariatePainter} in this
 * library draws bundle fills unconditionally, so the switch has nothing left
 * to gate.
 * </p>
 *
 * @version 1.0 ported to infoVisTime in 2026
 * @since 2016
 */
public class StackedAreaChartPainter extends TimeSeriesMultivariatePainter {

	private final List<Color> colors;

	public StackedAreaChartPainter(List<ITimeSeriesUnivariate> timeSeriesBundle, List<Color> colors) {
		super(null, timeSeriesBundle);

		if (colors.size() < timeSeriesBundle.size())
			throw new IllegalArgumentException("StackedAreaChartPainter: fewer colors than series in the bundle");

		this.colors = colors;

		checkValueIntegrity();

		initializeStackedTimeSeriesBundle();
	}

	public StackedAreaChartPainter(ITimeSeriesMultivariate timeSeriesMultivariate, List<Color> colors) {
		this(timeSeriesMultivariate.getTimeSeriesList(), colors);
	}

	private void checkValueIntegrity() {
		for (ITimeSeriesUnivariate ts : timeSeriesBundle)
			for (Double v : ts.getValues())
				if (v < 0)
					throw new IllegalArgumentException(
							"StackedAreaChartPainter: negative value in time series detected: " + v);
	}

	/**
	 * Replaces {@code timeSeriesBundle} with its cumulative-sum transform: the
	 * first entry becomes the full stack height (every series summed), the last
	 * entry the smallest (the first original series alone). Drawing each
	 * cumulative line and filling the band between consecutive ones (see
	 * {@link #setRectangle}) then stacks each original series' own value on top
	 * of the ones before it. The original-to-color mapping (each original
	 * series keeps its own {@code colors} entry) survives the reversal: see
	 * {@link #initializeBundleShapeAndFillAttributes}.
	 */
	private void initializeStackedTimeSeriesBundle() {
		List<ITimeSeriesUnivariate> stackedBundle = new ArrayList<>();

		SortedSet<Long> timeStamps = new TreeSet<>();
		for (ITimeSeriesUnivariate ts : timeSeriesBundle)
			timeStamps.addAll(ts.getTimestamps());

		Map<Long, Double> cumulativeValues = new LinkedHashMap<>();
		for (Long timeStamp : timeStamps)
			cumulativeValues.put(timeStamp, 0.0);

		for (ITimeSeriesUnivariate ts : timeSeriesBundle) {
			for (Long timeStamp : timeStamps) {
				if (ts.getFirstTimestamp() > timeStamp || ts.getLastTimestamp() < timeStamp)
					continue;

				double value = ts.getValue(timeStamp, true);
				if (!Double.isNaN(value))
					cumulativeValues.put(timeStamp, cumulativeValues.get(timeStamp) + value);
			}

			// prepended: the order needs to be inverted (iterative filling above)
			stackedBundle.add(0, new TimeSeriesUnivariate(new ArrayList<>(cumulativeValues.keySet()),
					new ArrayList<>(cumulativeValues.values())));
		}

		this.timeSeriesBundle = stackedBundle;

		initializeBundleShapeAndFillAttributes();
	}

	/**
	 * The true peak of the full stack (every series summed) -- the first entry
	 * of the already-computed stacked bundle, see
	 * {@link #initializeStackedTimeSeriesBundle}. The stack's floor is always 0
	 * (see this class' non-negative value integrity criterion). Use both to
	 * size the enclosing panel's y-axis exactly, rather than a looser bound
	 * derived from each original series' own max.
	 */
	public double getStackedMaxValue() {
		return TimeSeriesTools.getMaxValue(timeSeriesBundle.get(0));
	}

	@Override
	protected void initializeBundleShapeAndFillAttributes() {
		super.initializeBundleShapeAndFillAttributes();

		// called once, harmlessly, with the unstacked bundle from the base
		// constructor before this class's own fields exist -- see this class's
		// constructor, which calls it again (properly) after stacking
		if (colors == null)
			return;

		int c = colors.size() - 1;
		for (ITimeSeriesUnivariate ts : timeSeriesBundle) {
			ShapeAttributes shapeAttributes = timeSeriesBundleShapeAttributes.get(ts);
			shapeAttributes.setColor(colors.get(c--).darker());
			shapeAttributes.setStroke(stroke);
		}
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (getChartRectangle() == null)
			return;

		List<Point2D> lastPoints = null;
		int c = 0;

		// from smallest (last in the stacked bundle) to largest (first) -- each
		// band fills between the previous (smaller) and current (larger)
		// cumulative line
		List<ITimeSeriesUnivariate> keyArray = new ArrayList<>(timeSeriesBundlePoints.keySet());
		for (int i = keyArray.size() - 1; i >= 0; i--) {
			ITimeSeriesUnivariate ts = keyArray.get(i);
			List<Point2D> currentPoints = timeSeriesBundlePoints.get(ts);

			Path2D fillPath = lastPoints == null
					? AreaFillPathTools.createFillPath(currentPoints, getChartRectangle())
					: AreaFillPathTools.createAreaFillPath(lastPoints, currentPoints, getChartRectangle());

			FillAttributes fillAttributes = new FillAttributes();
			fillAttributes.setFillPaths(Collections.singletonList(fillPath));
			fillAttributes.setFillPathColor(colors.get(c++));

			timeSeriesBundleFillAttributes.put(ts, new ArrayList<>(Arrays.asList(fillAttributes)));

			lastPoints = currentPoints;
		}
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		super.setStroke(stroke);

		initializeBundleShapeAndFillAttributes();
	}
}
