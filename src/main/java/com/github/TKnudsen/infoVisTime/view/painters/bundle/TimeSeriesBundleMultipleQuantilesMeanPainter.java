package com.github.TKnudsen.infoVisTime.view.painters.bundle;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.timeseries.data.multivariate.ITimeSeriesMultivariate;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * <p>
 * Overlays one quantile-mean band (lower quantile/mean/upper quantile,
 * styled dashed/thick/dashed) per {@link ITimeSeriesMultivariate} in {@code
 * timeSeriesBundles}, each in its own color -- e.g. comparing several
 * portfolios' return distributions on one chart, rather than just one.
 * Quartile shading is always off here (see {@link #setShowQuartiles}): the
 * inherited mechanism shades a single bundle's 25%/75% percentile region,
 * which has no well-defined meaning across several independently-quantiled
 * bundles at once.
 * </p>
 *
 * <p>
 * The original TimeSeriesLib class this replaces took the same {@code
 * quantile} parameter but never actually used it for the per-bundle bands --
 * its bundle-building override always called the min/mean/max helper
 * (quantile pinned to {@code 0.0}) regardless of what was passed in, making
 * it behaviorally identical to its sibling {@code
 * TimeSeriesMultivariateMultipleMinMaxMeanPainter} no matter the argument.
 * This version genuinely applies {@code quantile} to every sub-bundle.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class TimeSeriesBundleMultipleQuantilesMeanPainter extends TimeSeriesBundleQuantilesMeanPainter {

	private final List<ITimeSeriesMultivariate> timeSeriesBundles;
	private final List<Color> timeSeriesBundlesColors;

	public TimeSeriesBundleMultipleQuantilesMeanPainter(ITimeSeriesUnivariate representant,
			List<ITimeSeriesMultivariate> timeSeriesBundles, List<Color> timeSeriesBundlesColors, double quantile) {
		super(representant, timeSeriesBundles.get(0), quantile);

		this.timeSeriesBundles = timeSeriesBundles;
		this.timeSeriesBundlesColors = timeSeriesBundlesColors;

		setShowQuartiles(false);

		// The base constructor already ran its own single-bundle initialization
		// (against timeSeriesBundles.get(0) alone) before these fields existed --
		// replace it now with the real, multi-bundle result.
		initializeMultipleBundleShapeAndFillAttributes(quantile);
	}

	private void initializeMultipleBundleShapeAndFillAttributes(double quantile) {
		Map<ITimeSeriesUnivariate, ShapeAttributes> shapeAttributes = new IdentityHashMap<>();
		Map<ITimeSeriesUnivariate, List<FillAttributes>> fillAttributes = new IdentityHashMap<>();

		List<ITimeSeriesUnivariate> bundles = new ArrayList<>();
		int index = 0;
		for (ITimeSeriesMultivariate tsmv : timeSeriesBundles) {
			List<ITimeSeriesUnivariate> quantilesMeanBundle = createQuantilesMeanTimeSeriesBundle(
					tsmv.getTimeSeriesList(), quantile);

			Color color = timeSeriesBundlesColors.get(index);
			shapeAttributes.put(quantilesMeanBundle.get(0),
					new ShapeAttributes(color, DisplayTools.standardLightDashedStroke));
			shapeAttributes.put(quantilesMeanBundle.get(1), new ShapeAttributes(color, DisplayTools.thickStroke));
			shapeAttributes.put(quantilesMeanBundle.get(2),
					new ShapeAttributes(color, DisplayTools.standardLightDashedStroke));

			bundles.addAll(quantilesMeanBundle);
			index++;
		}

		for (ITimeSeriesUnivariate ts : bundles)
			fillAttributes.put(ts, new ArrayList<>(Arrays.asList(new FillAttributes())));

		this.timeSeriesBundle = bundles;
		this.timeSeriesBundleShapeAttributes = shapeAttributes;
		this.timeSeriesBundleFillAttributes = fillAttributes;
	}
}
