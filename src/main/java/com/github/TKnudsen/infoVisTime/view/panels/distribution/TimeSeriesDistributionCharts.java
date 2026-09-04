package com.github.TKnudsen.infoVisTime.view.panels.distribution;

import java.awt.Color;
import java.util.List;

import com.github.TKnudsen.DMandML.model.tools.density.GaussianKernelDensityEstimator;
import com.github.TKnudsen.infoVis.view.panels.distribution1D.KernelDensityChart;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.timeseries.operations.tools.TemporalKernelDensityEstimator;

/**
 * Factory for visualizing the value distribution of a time series. The
 * estimate itself has no time semantics -- it is a density over the series'
 * VALUES, only duration-weighted (via {@link TemporalKernelDensityEstimator})
 * to correct for non-equidistant sampling -- so the actual chart is infoVis's
 * generic, non-temporal {@link KernelDensityChart}; this class only wires the
 * time-series-specific data prep to it.
 *
 * @since 2026
 */
public final class TimeSeriesDistributionCharts {

	private TimeSeriesDistributionCharts() {
	}

	public static KernelDensityChart createValueDistributionChart(ITimeSeriesUnivariate timeSeries, double min,
			double max, int samples, double variance, Color fillColor) {
		TemporalKernelDensityEstimator estimator = new TemporalKernelDensityEstimator(variance);

		List<Double> evaluationPoints = GaussianKernelDensityEstimator.createEvaluationGrid(min, max, samples);
		List<Double> density = estimator.estimateValueDensity(timeSeries, evaluationPoints);

		return new KernelDensityChart(evaluationPoints, density, fillColor);
	}

}
