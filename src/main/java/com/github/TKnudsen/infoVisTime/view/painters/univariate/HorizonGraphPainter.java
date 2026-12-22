package com.github.TKnudsen.infoVisTime.view.painters.univariate;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

import com.github.TKnudsen.infoVis.view.visualChannels.color.colormaps.quantitative.AbstractColorMap1D;
import com.github.TKnudsen.infoVis.view.visualChannels.color.colormaps.quantitative.impl.RedBlueBipolarColorMap;
import com.github.TKnudsen.infoVis.view.visualChannels.position.IPositionEncodingFunction;
import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunction;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter;
import com.github.TKnudsen.infoVisTime.view.tools.FillAreaTools;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;
import com.github.TKnudsen.timeseries.data.ITimeSeries;
import com.github.TKnudsen.timeseries.data.univariate.TimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * Folds a single time series into {@code 2 * layersCount} horizontal value
 * bands ("layers"), each covering an equal slice of the distance from
 * {@code originValue} to the series' global min (negative layers) or max
 * (positive layers), and draws every layer as a filled area stretched across
 * the <em>same</em> full chart rectangle height -- values outside a layer's
 * own slice clamp to that layer's edge, so overlapping opaque, differently
 * colored layers (drawn back-to-front, outermost last) fold large excursions
 * into repeated saturated bands rather than requiring more vertical space.
 * </p>
 *
 * <p>
 * Reference: Reijner H.: The development of the horizon graph, 2008.
 * </p>
 *
 * <p>
 * <b>Real differences from the original</b>, all consequences of
 * {@link TimeSeriesPainter} not owning an axis the way axis-owning painters
 * used to:
 * <ul>
 * <li>No x-axis-type selection ({@code TimeAxisPainterType}) or zoom/pan
 * ({@code IPanning}/{@code IZooming}) -- both were about managing an owned
 * x-axis painter, which axis-owning duty now lives entirely on the enclosing
 * panel, same as every other painter in this package.</li>
 * <li>{@code logarithmicScale} is dropped entirely: in the original it only
 * ever configured the outer, never-drawn {@code yAxisPainter} inherited from
 * {@code XYAxisNumericalChartPainter} ({@code setDrawYAxis(false)} is set
 * unconditionally) -- every actual layer used its own separate, always-linear
 * {@code YAxisNumericalPainter}, so the flag had no effect on rendering to
 * begin with.</li>
 * <li>NaN markers are drawn once for the whole chart (inherited from
 * {@link TimeSeriesPainter}, driven by the same source series every layer is
 * derived from) rather than once per layer -- the original's per-layer NaN
 * markers were exact duplicates of each other at the same screen positions,
 * so this is a strict simplification, not a capability loss.</li>
 * </ul>
 * </p>
 *
 * @version 1.1 revised in September 2026
 * @since 2014
 */
public class HorizonGraphPainter extends TimeSeriesPainter {

	private final double minGlobal;
	private final double maxGlobal;

	private double originValue;
	private int layersCount;

	private final boolean mirrorNegatives;

	private AbstractColorMap1D bipolarColorMap = (AbstractColorMap1D) RedBlueBipolarColorMap.getInstance();

	private SortedMap<Integer, Color> layerColors;
	private SortedMap<Integer, FillAttributes> layerFillAttributes;
	private SortedMap<Integer, List<Point2D>> layerScreenPoints;

	public HorizonGraphPainter(ITimeSeries<? extends Double> timeSeries) {
		this(timeSeries, defaultOrigin(timeSeries), 3);
	}

	public HorizonGraphPainter(ITimeSeries<? extends Double> timeSeries, double originValue, int layersCount) {
		this(timeSeries, originValue, layersCount, false);
	}

	public HorizonGraphPainter(ITimeSeries<? extends Double> timeSeries, double originValue, int layersCount,
			boolean mirrorNegatives) {
		super(timeSeries);

		double[] range = ViewTransformationTools.getObservedValueRange(List.of(timeSeries));
		this.minGlobal = range[0];
		this.maxGlobal = range[1];

		if (!Double.isFinite(originValue) || originValue < minGlobal || originValue > maxGlobal)
			throw new IllegalArgumentException(
					"HorizonGraphPainter: originValue must be between min and max of the time series");

		this.originValue = originValue;
		this.mirrorNegatives = mirrorNegatives;

		setLayersCount(layersCount);
	}

	/** Computes the existing time-weighted mean while excluding all missing observations. */
	protected static double defaultOrigin(ITimeSeries<? extends Double> series) {
		List<Long> timestamps = new ArrayList<>();
		List<Double> values = new ArrayList<>();
		for (int i = 0; i < series.size(); i++) {
			timestamps.add(series.getTimestamp(i));
			Double value = series.getValue(i);
			values.add(ViewTransformationTools.isObservedValue(series, value) ? value : null);
		}
		double mean = TimeSeriesTools.getMean(new TimeSeriesUnivariate(timestamps, values));
		if (Double.isFinite(mean))
			return mean;
		double[] range = ViewTransformationTools.getObservedValueRange(List.of(series));
		return range[0] / 2 + range[1] / 2;
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (rectangle == null || layerColors == null)
			return;

		layerScreenPoints = new TreeMap<>();
		for (Integer layer : layerColors.keySet())
			layerScreenPoints.put(layer, computeLayerScreenPoints(layer));
	}

	/**
	 * Maps the shared time series into layer {@code layer}'s own screen points:
	 * clamps every value into that layer's local slice, negates it for a
	 * negative layer (so its derived values -- like a positive layer's -- grow
	 * away from zero), then maps through a {@link PositionEncodingFunction}
	 * scoped to that slice and stretched across the full chart rectangle height.
	 * Also refreshes {@code layer}'s {@link FillAttributes} paths against the
	 * same encoding, so {@link #drawLayer} can draw the fill straight from
	 * there.
	 */
	private List<Point2D> computeLayerScreenPoints(int layer) {
		double[] localMinMax = calculateLocalMinMaxForLayer(layer);
		boolean negate = layer < 0;

		double domainMin = negate ? -localMinMax[1] : localMinMax[0];
		double domainMax = negate ? -localMinMax[0] : localMinMax[1];
		boolean flip = negate ? !mirrorNegatives : true;

		IPositionEncodingFunction yEncoding = new PositionEncodingFunction(domainMin, domainMax,
				getChartRectangle().getMinY(), getChartRectangle().getMaxY(), flip);

		List<Point2D> points = new ArrayList<>();
		for (int i = 0; i < timeSeries.size(); i++) {
			Double value = timeSeries.getValue(i);
			if (!ViewTransformationTools.isObservedValue(timeSeries, value)) {
				points.add(new Point2D.Double(getXPixelValue(timeSeries.getTimestamp(i)), Double.NaN));
				continue;
			}
			double v = value;

			v = Math.max(localMinMax[0], Math.min(localMinMax[1], v));
			if (negate)
				v = -v;

			points.add(new Point2D.Double(getXPixelValue(timeSeries.getTimestamp(i)), yEncoding.apply(v)));
		}

		FillAreaTools.updatePaths(layerFillAttributes.get(layer), points, getChartRectangle(), domainMin, domainMax,
				yEncoding, false);

		return points;
	}

	/**
	 * The value range covered by {@code layer}, as an equal slice of the
	 * distance from {@link #originValue} to the series' global min ({@code
	 * layer < 0}) or max ({@code layer >= 0}) -- e.g. layer {@code -1} spans
	 * {@code [originValue - deltaV, originValue]}, layer {@code 0} spans
	 * {@code [originValue, originValue + deltaV]}. Values are in the original
	 * (pre-negation) domain regardless of layer sign.
	 */
	private double[] calculateLocalMinMaxForLayer(int layer) {
		double deltaV = (layer < 0 ? (originValue - minGlobal) : (maxGlobal - originValue)) / layersCount;

		double currentMin = layer < 0 ? originValue - Math.abs(layer) * deltaV : originValue + layer * deltaV;
		double currentMax = currentMin + deltaV;

		return new double[] { currentMin, currentMax };
	}

	private Color getColorForLayer(int layer) {
		float value = layer + layersCount;
		value /= (2 * layersCount);
		return getBipolarColorMap().getColor(value);
	}

	@Override
	public void drawChart(Graphics2D g2, boolean drawPath, boolean drawDots) {
		if (getChartRectangle() == null || layerScreenPoints == null)
			return;

		// negatives, innermost (-1) first -- outermost layer paints last, on top
		for (int i = -1; i >= -layersCount; i--)
			drawLayer(g2, i, drawPath);

		// positives, innermost (0) first -- outermost layer paints last, on top
		for (int i = 0; i < layersCount; i++)
			drawLayer(g2, i, drawPath);
	}

	private void drawLayer(Graphics2D g2, int layer, boolean drawPath) {
		FillAreaTools.draw(g2, layerFillAttributes.get(layer), true, layerColors.get(layer));

		drawScreenPoints(g2, layerScreenPoints.get(layer), layerColors.get(layer), stroke, drawPath);
	}

	private void recomputeLayerColorsAndFillAttributes() {
		layerColors = new TreeMap<>();
		layerFillAttributes = new TreeMap<>();

		for (int i = -layersCount; i < layersCount; i++) {
			Color color = getColorForLayer(i);
			layerColors.put(i, color);

			FillAttributes fillAttributes = new FillAttributes();
			fillAttributes.setFillPathColor(color);
			layerFillAttributes.put(i, fillAttributes);
		}

		setRectangle(getRectangle());
	}

	public boolean isMirrorNegatives() {
		return mirrorNegatives;
	}

	public double getOriginValue() {
		return originValue;
	}

	public void setOriginValue(double originValue) {
		if (!Double.isFinite(originValue) || originValue < minGlobal || originValue > maxGlobal)
			throw new IllegalArgumentException(
					"HorizonGraphPainter: originValue must be between min and max of the time series");

		this.originValue = originValue;

		recomputeLayerColorsAndFillAttributes();
	}

	public int getLayersCount() {
		return layersCount;
	}

	public void setLayersCount(int layersCount) {
		if (layersCount < 1)
			throw new IllegalArgumentException("HorizonGraphPainter: layersCount must be greater than 0");

		this.layersCount = layersCount;

		recomputeLayerColorsAndFillAttributes();
	}

	public AbstractColorMap1D getBipolarColorMap() {
		return bipolarColorMap;
	}

	public void setBipolarColorMap(AbstractColorMap1D bipolarColorMap) {
		this.bipolarColorMap = bipolarColorMap;

		recomputeLayerColorsAndFillAttributes();
	}
}
