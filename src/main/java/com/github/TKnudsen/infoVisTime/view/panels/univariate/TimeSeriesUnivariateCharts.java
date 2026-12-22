package com.github.TKnudsen.infoVisTime.view.panels.univariate;

import java.awt.Color;
import java.util.List;

import com.github.TKnudsen.infoVisTime.view.painters.axis.ImportantTimeStampsPainter;
import com.github.TKnudsen.ComplexDataObject.data.time.TimeQuantization;
import com.github.TKnudsen.infoVis.view.painters.string.TitlePainter;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;
import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;

/**
 * <p>
 * Factory for a general-purpose, fully-annotated {@link TimeSeriesUnivariateChart}.
 * Callers own any further Swing composition (titled borders, empty-state
 * fallback panels, layout) -- e.g. via {@code
 * com.github.TKnudsen.infoVis.view.tools.BorderTools#wrapWithTitle}, not this
 * class, which is scoped to chart configuration only.
 * </p>
 *
 * @version 2.0 -- both factory methods now return TimeSeriesUnivariateChart
 *          directly instead of JPanel, and createTitled's Swing titled-border
 *          wrapping and null/empty fallback (neither of which have anything to
 *          do with time series charting specifically) moved to callers, in
 *          September 2026
 */
public class TimeSeriesUnivariateCharts {

	/**
	 * Builds a chart titled {@code attribute} (via an in-chart {@link
	 * TitlePainter} overlay), with a collision-aware x-axis showing
	 * {@code ts}'s first/last timestamps and a y-axis anchored at zero
	 * whenever {@code ts} doesn't cross it (e.g. an all-positive series
	 * gets a zero floor instead of auto-scaling to its minimum).
	 *
	 * @param attribute the title to display, e.g. the plotted attribute's name
	 * @param ts        the time series to plot; must not be null
	 * @return the configured chart
	 */
	public static TimeSeriesUnivariateChart create(String attribute, ITimeSeriesUnivariate ts) {
		TimeSeriesUnivariateChart chart = new TimeSeriesUnivariateChart(ts);
		chart.addChartPainter(new TitlePainter(attribute));

		ImportantTimeStampsPainter xAxisPainter = new ImportantTimeStampsPainter(ts.getFirstTimestamp(),
				ts.getLastTimestamp());
		// Left as single-row (the painter's own default): calculateMarkerPositions()
		// now avoids overlap itself -- a boundary-escalated label (e.g. a day change)
		// sacrifices a plain neighbor rather than needing a second row -- and this
		// panel's tight 25px x-axis legend height (below) rarely has room for a
		// second row of text anyway.
		chart.setXAxisPainter(xAxisPainter);

		// Scoped to this factory only -- shrinks the reserved axis-label bands from
		// the framework-wide defaults (30 bottom / 40 left, in
		// XYAxisChartRectangleLayout) to a tighter 25/35. Deliberately set
		// per-panel here rather than touching the shared default, which every
		// axis-based chart in the framework relies on unless it overrides it itself.
		chart.setXAxisLegendHeight(25);
		chart.setYAxisLegendWidth(35);

		// add zero level where useful
		double[] range = ViewTransformationTools.getObservedValueRange(List.of(ts));
		double min = range[0];
		double max = range[1];
		if (max > 0 && min > 0)
			chart.setYAxisMinValue(0.0);
		if (max < 0 && min < 0)
			chart.setYAxisMaxValue(0.0);

		return chart;
	}

	/**
	 * Builds a single-color {@link TimeSeriesUnivariateChart} with a
	 * zero-anchored y-axis and a duration-adaptive x-axis time granularity:
	 * {@link TimeQuantization#YEARS} once the series spans more than 24
	 * months, {@link TimeQuantization#MONTHS} otherwise -- avoids the default
	 * axis crowding into unreadable diagonal day-level labels over a
	 * multi-year span.
	 *
	 * <p>
	 * {@code ts} must be non-null and non-empty -- unlike a generic UI
	 * component, a chart cannot represent "no data" (its axes are computed
	 * from the series' own first/last timestamp and value range). A caller
	 * with a possibly-missing series checks that itself before calling this.
	 *
	 * @param ts    the time series to plot; must not be null or empty
	 * @param color the chart line color
	 * @return the configured chart
	 */
	public static TimeSeriesUnivariateChart createWithAdaptiveGranularity(ITimeSeriesUnivariate ts, Color color) {
		TimeSeriesUnivariateChart chart = new TimeSeriesUnivariateChart(ts);
		chart.setDrawXAxis(true);
		chart.setDrawYAxis(true);
		chart.setPaint(color);
		chart.setXAxisLegendHeight(25);
		chart.setYAxisLegendWidth(25);
		chart.setYAxisMinValue(0.0);

		long startTime = ts.getFirstTimestamp();
		long endTime = ts.getLastTimestamp();
		long monthsSpanned = (endTime - startTime) / (30L * 24 * 60 * 60 * 1000);
		TimeQuantization quantization = monthsSpanned > 24 ? TimeQuantization.YEARS : TimeQuantization.MONTHS;
		chart.setXAxisPainter(new ImportantTimeStampsPainter(startTime, endTime, quantization));

		return chart;
	}
}
