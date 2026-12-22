package com.github.TKnudsen.infoVisTime.view.painters.axis;

import java.util.AbstractMap;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeDuration;
import com.github.TKnudsen.ComplexDataObject.data.time.TimeQuantization;
import com.github.TKnudsen.infoVis.view.painters.axis.AxisCartTools;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalPainter;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * An x-axis painter for RELATIVE, elapsed-time values -- e.g. "0 ms, 5 ms, 10
 * ms" or "0 s, 30 s, 1 min" -- i.e. {@link java.time.Duration} semantics.
 * </p>
 *
 * <p>
 * This is the counterpart to {@link AbstractTimeAxisPainter} and its
 * subclasses ({@code ImportantTimeStampsPainter}, {@code TimeAxisPainterDiagonal},
 * etc.), which format their {@code long} values as absolute calendar
 * timestamps ({@link java.time.Instant} semantics, via {@code new
 * Date(value)}). This class never converts through {@link java.util.Date} or
 * {@link java.util.Calendar} -- its {@code long} values are a plain
 * millisecond duration, not a point on the calendar, and its tick math is pure
 * arithmetic throughout since a duration never needs calendar alignment (no
 * DST, no variable month length).
 * </p>
 *
 * <p>
 * Deliberately does NOT extend {@code AbstractTimeAxisPainter}: that class's
 * {@code getStartTime()}/{@code getEndTime()} naming is calendar-flavored and
 * would misdescribe a duration axis's values.
 * </p>
 *
 * @version 1.1 -- snapped tick step to a nice round number in September 2026
 * @since 2026
 */
public class DurationAxisPainter extends XAxisNumericalPainter<Long> {

	public DurationAxisPainter(long minDurationMillis, long maxDurationMillis) {
		super(minDurationMillis, maxDurationMillis);
	}

	public DurationAxisPainter(Long minDurationMillis, Long maxDurationMillis) {
		super(minDurationMillis, maxDurationMillis);
	}

	@Override
	protected void calculateMarkerPositions(double minPixel, double maxPixel, double markerCount) {
		markerPositionsWithLabels = new CopyOnWriteArrayList<Entry<Double, String>>();

		long minV = Math.min(getMinValue(), getMaxValue());
		long maxV = Math.max(getMinValue(), getMaxValue());
		long span = maxV - minV;
		double width = maxPixel - minPixel;

		if (span <= 0 || width <= 0)
			return;

		// pick a step size -- the same "aim for markerCount ticks" math the
		// calendar-based axis painters use, just without any calendar alignment
		long approxStep = Math.max(1, (long) (span / markerCount));
		TimeQuantization quantization = TimeSeriesTools.calculateSuitableTimeQuantization(approxStep);
		long unitMillis = new TimeDuration(quantization, 1).getDuration();
		// Snapped to a "nice" round number of units (1, 2, 5, 10, 20, 25, 50, 100,
		// ...) via the same utility numeric axes already use for their own tick
		// spacing -- a plain round() gave labels like "93 d, 186 d, 279 d" (whatever
		// the raw division happened to land on), not the round "100 d, 200 d, 300 d"
		// a viewer expects from an axis.
		long stepUnits = Math.max(1,
				(long) AxisCartTools.suggestMeaningfulValueIntervalLinear(approxStep / (double) unitMillis));
		long stepMillis = stepUnits * unitMillis;

		// first tick: the smallest multiple of stepMillis, counted from absolute
		// zero rather than from minV, that still falls within [minV, maxV] --
		// mirrors how the calendar-based painters align to month/year boundaries
		// rather than to the series' own arbitrary start, producing round labels
		// like "0, 100, 200" instead of "37, 137, 237"
		if (stepMillis <= 0)
			return;
		long firstTick;
		try {
			firstTick = Math.multiplyExact(Math.ceilDiv(minV, stepMillis), stepMillis);
		} catch (ArithmeticException ex) {
			return;
		}

		for (long current = firstTick; current <= maxV; current += stepMillis) {
			double x = ((current - minV) / (double) span) * width;
			String label = formatDuration(current, quantization, unitMillis);
			markerPositionsWithLabels.add(new AbstractMap.SimpleEntry<Double, String>(minPixel + x, label));
			if (maxV - current < stepMillis)
				break;
		}
	}

	/**
	 * The tooltip's values are a plain millisecond duration too (not a calendar
	 * instant), so -- like the axis labels -- it never converts through
	 * {@link java.util.Date}. Unlike the single-unit axis labels, it shows a full
	 * breakdown (e.g. "2h 5min 30s 0ms") since a tooltip's job is to give the
	 * precise value under the cursor, not just echo the current tick's unit.
	 */
	@Override
	protected String formatTooltipValue(Number worldValue) {
		long value = worldValue.longValue();
		long days = Math.abs(value / 86_400_000L);
		long remainder = Math.abs(value % 86_400_000L);
		long hours = remainder / 3_600_000L;
		remainder %= 3_600_000L;
		long minutes = remainder / 60_000L;
		remainder %= 60_000L;
		long seconds = remainder / 1_000L;
		long millis = remainder % 1_000L;

		StringBuilder sb = new StringBuilder();
		if (value < 0)
			sb.append("-");
		if (days > 0)
			sb.append(days).append("d ");
		if (days > 0 || hours > 0)
			sb.append(hours).append("h ");
		if (days > 0 || hours > 0 || minutes > 0)
			sb.append(minutes).append("min ");
		if (days > 0 || hours > 0 || minutes > 0 || seconds > 0)
			sb.append(seconds).append("s ");
		sb.append(millis).append("ms");

		return sb.toString();
	}

	/**
	 * Formats {@code durationMillis} as a whole number of {@code quantization}
	 * units (e.g. "200 ms", "5 min"). Unlike the calendar-based painters, no
	 * boundary-expansion is needed: every duration label is self-contained, there
	 * is no sub-field ambiguity to resolve against a wider date.
	 */
	private static String formatDuration(long durationMillis, TimeQuantization quantization, long unitMillis) {
		long units = Math.round(durationMillis / (double) unitMillis);
		return units + " " + unitSuffix(quantization);
	}

	private static String unitSuffix(TimeQuantization quantization) {
		switch (quantization) {
		case MILLISECONDS:
			return "ms";
		case SECONDS:
			return "s";
		case MINUTES:
			return "min";
		case HOURS:
			return "h";
		case DAYS:
			return "d";
		case WEEKS:
			return "w";
		case MONTHS:
			return "mo";
		case QUARTER:
			return "q";
		case YEARS:
			return "y";
		case DECADES:
			return "decades";
		default:
			return quantization.toString();
		}
	}
}
