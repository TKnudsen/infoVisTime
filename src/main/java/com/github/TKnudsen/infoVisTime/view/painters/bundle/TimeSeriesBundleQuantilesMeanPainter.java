package com.github.TKnudsen.infoVisTime.view.painters.bundle;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;

import com.github.TKnudsen.infoVis.view.tools.ColorTools;
import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.tools.AreaFillPathTools;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * A {@link TimeSeriesBundlePainter} that replaces the given
 * {@code timeSeriesBundle} with a derived 3-series band -- a lower quantile,
 * the mean, and an upper quantile, styled dashed/thick/dashed -- and optionally
 * shades the separate 25%/75% quartile region behind it.
 * </p>
 *
 * @version 1.1 revised in September 2026
 * @since 2016
 */
public class TimeSeriesBundleQuantilesMeanPainter extends TimeSeriesBundlePainter {

	private final List<ITimeSeriesUnivariate> originalTimeSeriesBundle;
	private final double borderQuantiles;

	private boolean showQuartiles = true;
	/**
	 * Whether the dashed lower/upper border lines (index 0/2 of the 3-series
	 * min/mean/max-style bundle -- see {@link #createQuantilesMeanTimeSeriesBundle})
	 * are drawn. Default {@code true}; turn off to show only the mean line plus,
	 * if {@link #isShowQuartiles()}, the quartile band -- e.g. for a short
	 * series where the dashed border segments read as disconnected diagonal
	 * marks rather than a helpful envelope.
	 */
	private boolean showBorderLines = true;
	protected List<ITimeSeriesUnivariate> timeSeriesQuartileBundle;

	private Path2D quantilesFillPath;
	private Color quartilesFillPathColor;
	private Stroke meanPaintStroke = DisplayTools.thickStroke;

	public TimeSeriesBundleQuantilesMeanPainter(ITimeSeriesUnivariate representant,
			List<ITimeSeriesUnivariate> timeSeriesBundle, double borderQuantiles) {
		super(representant, timeSeriesBundle);

		this.originalTimeSeriesBundle = timeSeriesBundle;
		this.borderQuantiles = borderQuantiles;

		initializeQuantilesMeanPainter();

		if (showQuartiles)
			refreshQuartileBundleVisualization();
	}

	public TimeSeriesBundleQuantilesMeanPainter(ITimeSeriesUnivariate representant,
			ITimeSeriesMultivariate timeSeriesMultivariate, double borderQuantiles) {
		this(representant, timeSeriesMultivariate.getTimeSeriesList(), borderQuantiles);
	}

	@Override
	protected void initializeBundleShapeAndFillAttributes() {
		// deferred to initializeQuantilesMeanPainter(), which runs after
		// originalTimeSeriesBundle/borderQuantiles are set -- the base class calls
		// this hook from its own constructor, before this class's fields exist
	}

	private void initializeQuantilesMeanPainter() {
		timeSeriesBundleShapeAttributes = new IdentityHashMap<>();

		timeSeriesBundle = createQuantilesMeanTimeSeriesBundle(originalTimeSeriesBundle, borderQuantiles);
		timeSeriesBundleShapeAttributes.put(timeSeriesBundle.get(0),
				new ShapeAttributes(getPaint(), DisplayTools.standardDashedStroke));
		timeSeriesBundleShapeAttributes.put(timeSeriesBundle.get(1),
				new ShapeAttributes(getPaint(), getMeanPaintStroke()));
		timeSeriesBundleShapeAttributes.put(timeSeriesBundle.get(2),
				new ShapeAttributes(getPaint(), DisplayTools.standardDashedStroke));

		timeSeriesBundleFillAttributes = new IdentityHashMap<>();
		for (ITimeSeriesUnivariate ts : timeSeriesBundle)
			timeSeriesBundleFillAttributes.put(ts, new ArrayList<>(Arrays.asList(new FillAttributes())));
	}

	@Override
	public void drawChart(Graphics2D g2, boolean drawPath, boolean drawDots) {
		if (getChartRectangle() == null)
			return;

		if (showQuartiles && quantilesFillPath != null) {
			Paint savedPaint = g2.getPaint();
			g2.setPaint(quartilesFillPathColor);
			g2.fill(quantilesFillPath);
			g2.setPaint(savedPaint);
		}

		if (showBorderLines)
			super.drawChart(g2, drawPath, drawDots);
		else
			for (int i = 1; i < timeSeriesBundle.size(); i += 3) {
				ITimeSeriesUnivariate meanSeries = timeSeriesBundle.get(i);
				ShapeAttributes meanAttributes = timeSeriesBundleShapeAttributes.get(meanSeries);
				drawScreenPoints(g2, timeSeriesBundlePoints.get(meanSeries), meanAttributes.getColor(),
						meanAttributes.getStroke(), drawPath);
			}

		if (showQuartiles && timeSeriesQuartileBundle != null)
			for (ITimeSeriesUnivariate ts : timeSeriesQuartileBundle) {
				ShapeAttributes shapeAttributes = timeSeriesBundleShapeAttributes.get(ts);
				drawScreenPoints(g2, timeSeriesBundlePoints.get(ts), shapeAttributes.getColor(),
						shapeAttributes.getStroke(), drawPath);
			}
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (rectangle == null)
			return;

		if (timeSeriesQuartileBundle != null) {
			for (ITimeSeriesUnivariate ts : timeSeriesQuartileBundle)
				timeSeriesBundlePoints.put(ts, mapToScreenPoints(ts));

			List<Point2D> lowerPoints = timeSeriesBundlePoints.get(timeSeriesQuartileBundle.get(0));
			List<Point2D> upperPoints = timeSeriesBundlePoints.get(timeSeriesQuartileBundle.get(1));
			quantilesFillPath = AreaFillPathTools.createAreaFillPath(lowerPoints, upperPoints, getChartRectangle());
		}
	}

	/** Protected so {@link TimeSeriesBundleMultipleQuantilesMeanPainter} can reuse it per sub-bundle. */
	protected static List<ITimeSeriesUnivariate> createQuantilesMeanTimeSeriesBundle(
			List<ITimeSeriesUnivariate> timeSeriesInput, double quantil) {

		ITimeSeriesUnivariate[] timeSeriesList = TimeSeriesTools
				.computeQuantilesQuartilesMeanTimeSeries(timeSeriesInput, quantil);

		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		bundle.add(timeSeriesList[0]); // lower quantile
		bundle.add(timeSeriesList[2]); // mean
		bundle.add(timeSeriesList[5]); // upper quantile

		return bundle;
	}

	/**
	 * The 25%/75% quartile pair, computed separately from the lower/mean/upper
	 * quantile bundle above -- always at the 0.0-quantile call (i.e. genuinely the
	 * first/third quartile, independent of {@code borderQuantiles}).
	 */
	private static List<ITimeSeriesUnivariate> createQuartilesTimeSeriesBundle(
			List<ITimeSeriesUnivariate> timeSeriesInput) {

		ITimeSeriesUnivariate[] timeSeriesList = TimeSeriesTools
				.computeQuantilesQuartilesMeanTimeSeries(timeSeriesInput, 0.0);

		List<ITimeSeriesUnivariate> bundle = new ArrayList<>();
		bundle.add(timeSeriesList[1]); // lower quartile
		bundle.add(timeSeriesList[4]); // upper quartile

		return bundle;
	}

	private void refreshQuartileBundleVisualization() {
		timeSeriesQuartileBundle = createQuartilesTimeSeriesBundle(originalTimeSeriesBundle);

		timeSeriesBundleShapeAttributes.put(timeSeriesQuartileBundle.get(0),
				new ShapeAttributes(getPaint(), DisplayTools.standardStroke));
		timeSeriesBundleShapeAttributes.put(timeSeriesQuartileBundle.get(1),
				new ShapeAttributes(getPaint(), DisplayTools.standardStroke));

		timeSeriesBundleFillAttributes.put(timeSeriesQuartileBundle.get(0),
				new ArrayList<>(Arrays.asList(new FillAttributes())));
		timeSeriesBundleFillAttributes.put(timeSeriesQuartileBundle.get(1),
				new ArrayList<>(Arrays.asList(new FillAttributes())));

		quartilesFillPathColor = ColorTools.setAlpha(getPaint(), 0.25f);
	}

	public boolean isShowQuartiles() {
		return showQuartiles;
	}

	public boolean isShowBorderLines() {
		return showBorderLines;
	}

	public void setShowBorderLines(boolean showBorderLines) {
		this.showBorderLines = showBorderLines;
	}

	public void setShowQuartiles(boolean showQuartiles) {
		this.showQuartiles = showQuartiles;

		if (showQuartiles)
			refreshQuartileBundleVisualization();

		setRectangle(getRectangle());
	}

	@Override
	public void setPaint(Paint paint) {
		super.setPaint(paint);

		if (showQuartiles && originalTimeSeriesBundle != null)
			refreshQuartileBundleVisualization();
	}

	public Stroke getMeanPaintStroke() {
		if (meanPaintStroke == null)
			return DisplayTools.thickStroke;
		return meanPaintStroke;
	}

	public void setMeanPaintStroke(Stroke meanPaintStroke) {
		this.meanPaintStroke = meanPaintStroke;
	}
}
