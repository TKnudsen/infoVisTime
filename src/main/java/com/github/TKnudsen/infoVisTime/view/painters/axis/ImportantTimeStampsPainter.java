package com.github.TKnudsen.infoVisTime.view.painters.axis;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Stroke;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeQuantization;
import com.github.TKnudsen.infoVis.view.painters.axis.AxisLineAlignment;
import com.github.TKnudsen.infoVis.view.tools.DisplayTools;

/**
 * <p>
 * A time axis painter that uses important time stamps such as years, months,
 * etc. to label a time axis.
 * </p>
 *
 * @version 2.3 -- generalized boundary-label escalation to every granularity,
 *          and single-row layout now sacrifices a plain neighbor label rather
 *          than a boundary-escalated one when both cannot fit, so a second
 *          label row is rarely needed in September 2026
 * @since 2013
 */
public class ImportantTimeStampsPainter extends AbstractTimeAxisPainter {

	private final TimeQuantization timeQuantization;
	private boolean sumValues = false;
	private boolean startAtZero = false;
	private int minimumNrOfTimestamps = 2;
	private boolean paintAxisOnTwoRows = false;

	public ImportantTimeStampsPainter(Long startTime, Long endTime) {
		this(startTime, endTime, TimeQuantization.YEARS);
	}

	public ImportantTimeStampsPainter(Long startTime, Long endTime, TimeQuantization timeQuantization) {
		super(startTime, endTime);

		if (timeQuantization == null)
			throw new IllegalArgumentException("ImportantTimeStampsPainter: timeQuantization must not be null");

		this.timeQuantization = timeQuantization;
	}

	@Override
	protected void calculateMarkerPositions(double minPixel, double maxPixel, double markerCount) {
		markerPositionsWithLabels = new CopyOnWriteArrayList<Entry<Double, String>>();

		double width = maxPixel - minPixel;

		// Normalized regardless of whether getStartTime()/getEndTime() are given in
		// reversed order -- the pixel math below (current/offset/delta) is already
		// order-independent via min/abs, but calculateTimeAxisMarkersByTimeQuantization
		// requires startTime < endTime and previously received the raw, possibly
		// reversed values, silently returning zero markers for a reversed axis.
		long minTime = Math.min(getStartTime(), getEndTime());
		long maxTime = Math.max(getStartTime(), getEndTime());

		long current = minTime;
		long offset = current;
		double delta = (double) (maxTime - minTime);

		TimeQuantization localTimeQuantization = timeQuantization;
		List<Long> markerValues = calculateTimeAxisMarkersByTimeQuantization(minTime, maxTime, localTimeQuantization);
		if (markerValues == null || localTimeQuantization == null) {
			System.err.println(getClass() + ": unable to add marker positions. markervalues = " + markerValues
					+ ", localTimeQuantization = " + localTimeQuantization);
			return;
		}
		while (markerValues.size() < getMinimumNrOfTimestamps()
				&& localTimeQuantization != TimeQuantization.MILLISECONDS) {
			switch (localTimeQuantization) {
			case HOURS:
				localTimeQuantization = TimeQuantization.MINUTES;
				break;
			case MINUTES:
				localTimeQuantization = TimeQuantization.SECONDS;
				break;
			case SECONDS:
				localTimeQuantization = TimeQuantization.MILLISECONDS;
				break;
			case MILLISECONDS:
				break;
			case MONTHS:
				localTimeQuantization = TimeQuantization.DAYS;
				break;
			case YEARS:
				localTimeQuantization = TimeQuantization.MONTHS;
				break;
			case DAYS:
				localTimeQuantization = TimeQuantization.HOURS;
				break;
			default:
				throw new IllegalArgumentException(
						"ImportantTimeStampsPainter: Given TimeQuantization not supported yet.");
			}

			markerValues = calculateTimeAxisMarkersByTimeQuantization(minTime, maxTime, localTimeQuantization);
		}

		// Refinement above can bottom out at SECONDS with nothing to show (e.g. a
		// zero-length or otherwise degenerate range) -- markerValues.get(0) below
		// would throw IndexOutOfBoundsException without this guard.
		if (markerValues.isEmpty())
			return;

		SimpleDateFormat sdf;
		switch (localTimeQuantization) {
		case MILLISECONDS:
			sdf = new SimpleDateFormat("SSS");
			break;
		case HOURS:
			sdf = new SimpleDateFormat("HH");
			break;
		case MINUTES:
			sdf = new SimpleDateFormat("mm");
			break;
		case SECONDS:
			sdf = new SimpleDateFormat("ss");
			break;
		case MONTHS:
			sdf = new SimpleDateFormat("MM");
			break;
		case YEARS:
			sdf = new SimpleDateFormat("yyyy");
			break;
		case DAYS:
			sdf = new SimpleDateFormat("dd");
			break;
		default:
			throw new IllegalArgumentException("ImportantTimeStampsPainter: Given TimeQuantization not supported.");
		}

		int i = 0;
		long diff = startAtZero ? markerValues.get(0) - current : 0L;
		// Retained for the trailing tail-gap check further below; the forward loop
		// itself now tracks overlap via lastKeptRightEdge (an actual pixel footprint)
		// rather than this marker value.
		long lastKept = current;
		// The first candidate marker has nothing drawn to its left yet -- "current"
		// is just the series' raw start time, never itself rendered as a label -- so
		// it must never be skipped for "not enough room since the last kept label".
		// Without this, a series that starts only a bit before its first year
		// boundary (e.g. mid-2019 with 2020 as the first candidate) could suppress
		// that first, otherwise perfectly displayable, label.
		boolean firstCandidate = true;
		// Right edge (in pixels) of the last KEPT label's estimated footprint --
		// unlike a plain gap-since-last-tick check, this correctly accounts for how
		// far the PREVIOUS label itself extends, which matters once a wide
		// boundary-escalated label is in the mix (see below).
		double lastKeptRightEdge = Double.NEGATIVE_INFINITY;
		for (Long marker : markerValues) {
			double x = ((marker - offset - diff) / delta) * width;
			if (sumValues) {
				markerPositionsWithLabels
						.add(new AbstractMap.SimpleEntry<Double, String>(minPixel + x, String.valueOf(i)));
				i++;
				lastKept = marker;
			} else {
				Date d = new Date(marker);
				// Uses the final label text (after boundary-expansion, e.g. "01" -> "2024-01")
				// so the width estimate below reflects what actually gets drawn, not the
				// short pre-expansion form.
				String formatted = formatMarkerLabel(d, localTimeQuantization, sdf);
				// No FontMetrics available yet at this (layout-time) stage -- real
				// measurement happens later in drawAxisLabelsAndMarkers(), which has a
				// second, paint-time collision check via paintAxisOnTwoRows. This is a
				// conservative pre-filter so a mostly-clean single-row axis doesn't
				// carry obviously-too-dense candidate markers into that later check.
				// The width-based estimate below replaces an earlier rule that dropped
				// every even-numbered label against a flat 20px threshold; that rule only
				// made sense for year labels and ignored the label's actual length.
				double estimatedLabelWidth = Math.max(formatted.length(), 4) * 8.0;
				double left = minPixel + x - estimatedLabelWidth / 2.0;
				double right = minPixel + x + estimatedLabelWidth / 2.0;
				boolean overlapsPreviousLabel = !firstCandidate && left < lastKeptRightEdge;

				// A boundary-escalated label (e.g. a minutes-granularity tick landing on a
				// day/month/year boundary) is deliberately wider than its neighbors -- that
				// is the whole point, it is carrying more information -- so it must never be
				// dropped just because it does not fit in the gap a plain neighbor would
				// have needed.
				boolean isBoundaryLabel = coarsestBoundaryReached(d, localTimeQuantization) != localTimeQuantization;

				if (overlapsPreviousLabel && !isBoundaryLabel)
					continue; // an ordinary label: skip it, nothing lost but a repeat of the pattern

				if (overlapsPreviousLabel && isBoundaryLabel && !markerPositionsWithLabels.isEmpty())
					// Rather than pushing to a second row (which most embeddings don't have
					// vertical room for), sacrifice the plain, less informative label that
					// was about to collide with this one -- "23" giving way to "2026-09" is
					// a good trade. The candidate immediately AFTER this boundary label is
					// naturally handled the same way on its own turn, since lastKeptRightEdge
					// below now reflects this label's own (wide) footprint.
					markerPositionsWithLabels.remove(markerPositionsWithLabels.size() - 1);

				firstCandidate = false;

				markerPositionsWithLabels.add(new AbstractMap.SimpleEntry<Double, String>(minPixel + x, formatted));
				lastKept = marker;
				lastKeptRightEdge = right;
			}
		}

		// The forward accumulate-until-there's-room walk above can run out of
		// candidate markers before it ever gets back "in sync" with the true end of
		// the series -- e.g. a cadence of every third year (because two years' worth
		// of pixels wasn't quite enough room) can leave the axis line continuing well
		// past the last kept label with nothing labeled in that trailing gap, simply
		// because the next multiple-of-three year does not exist within the series'
		// actual end time. Mirrors the firstCandidate handling above: always give the
		// LAST available candidate its own fair check against the true trailing gap,
		// even if it does not fit the cadence established by earlier skips.
		if (!sumValues && !markerValues.isEmpty()) {
			long lastCandidate = markerValues.get(markerValues.size() - 1);
			if (lastCandidate != lastKept) {
				double tailGapPixels = ((lastCandidate - lastKept) / delta) * width;
				Date d = new Date(lastCandidate);
				String formatted = formatMarkerLabel(d, localTimeQuantization, sdf);
				double estimatedLabelWidth = Math.max(formatted.length(), 4) * 8.0;
				if (tailGapPixels >= estimatedLabelWidth) {
					double x = ((lastCandidate - offset - diff) / delta) * width;
					markerPositionsWithLabels.add(new AbstractMap.SimpleEntry<Double, String>(minPixel + x, formatted));
				}
			}
		}
	}

	@Override
	protected void drawAxisLabelsAndMarkers(Graphics2D g2, FontMetrics fm) {
		if (!paintAxisOnTwoRows) {
			super.drawAxisLabelsAndMarkers(g2, fm);
			return;
		}
		// Restoring Paint (not just Color) so a caller who set a non-solid Paint
		// (e.g. a GradientPaint) on this Graphics2D before invoking this method
		// gets it back afterwards, instead of it being collapsed to whatever
		// Color that Paint happened to report.
		Paint p = g2.getPaint();
		Stroke s = g2.getStroke();
		Font f = g2.getFont();

		g2.setStroke(stroke);
		g2.setFont(font);

		if (markerPositionsWithLabels == null)
			setAxisWorldCoordinates(getRectangle().getMinX(), getRectangle().getMaxX());

		// Tracks the rightmost occupied pixel on each row independently. A label is
		// placed on the top row if it doesn't collide with the last label placed on
		// the TOP row specifically; otherwise it falls back to the bottom row, which
		// is checked against the last label placed on the BOTTOM row. Previously a
		// single shared lastX/lastDown compared each new label only against its
		// immediate predecessor's row, so e.g. a bottom-row label directly below a
		// wide top-row label wasn't checked against that top label's true extent,
		// and once lastDown was true every subsequent label piled onto the bottom
		// row unconditionally.
		double topRowRight = Double.NEGATIVE_INFINITY;
		double bottomRowRight = Double.NEGATIVE_INFINITY;
		double gap = 2.0;
		for (Entry<Double, String> pair : markerPositionsWithLabels) {
			g2.setPaint(getPaint());
			float markerX = pair.getKey().floatValue();
			if (axisLineAlignment.equals(AxisLineAlignment.TOP))
				DisplayTools.drawLine(g2, markerX, (float) (getRectangle().getMinY() + markerLineWidth), markerX,
						(float) getRectangle().getMinY());
			else
				DisplayTools.drawLine(g2, markerX, (float) (getRectangle().getMaxY() - markerLineWidth), markerX,
						(float) getRectangle().getMaxY());
			g2.setColor(fontColor);

			if (drawLabels) {
				int labelWidth = fm.stringWidth(pair.getValue());
				double left = pair.getKey() + 1 - labelWidth * 0.4;
				double right = left + labelWidth;

				if (left >= topRowRight) {
					g2.drawString(pair.getValue(), (int) left, (int) ((getRectangle().getY()) + fm.getHeight() * 1.0) + 4);
					topRowRight = right + gap;
				} else if (left >= bottomRowRight) {
					g2.drawString(pair.getValue(), (int) left, (int) ((getRectangle().getY()) + fm.getHeight() * 2.0) + 4);
					bottomRowRight = right + gap;
				}
				// else: no room on either row -- skip rather than overplot
			}
		}

		g2.setFont(f);
		g2.setStroke(s);
		g2.setPaint(p);
	}

	/**
	 * @return the sumValues
	 */
	public boolean isSumValues() {
		return sumValues;
	}

	/**
	 * @param sumValues the sumValues to set
	 */
	public void setSumValues(boolean sumValues) {
		this.sumValues = sumValues;
	}

	/**
	 * @return the startAtZero
	 */
	public boolean isStartAtZero() {
		return startAtZero;
	}

	/**
	 * @param startAtZero the startAtZero to set
	 */
	public void setStartAtZero(boolean startAtZero) {
		this.startAtZero = startAtZero;
	}

	/**
	 * @return the paintAxisOnTwoRows
	 */
	public boolean isPaintAxisOnTwoRows() {
		return paintAxisOnTwoRows;
	}

	/**
	 * @param paintAxisOnTwoRows the paintAxisOnTwoRows to set
	 */
	public void setPaintAxisOnTwoRows(boolean paintAxisOnTwoRows) {
		this.paintAxisOnTwoRows = paintAxisOnTwoRows;
	}

	/**
	 * @return the minimumNrOfTimestamps
	 */
	public int getMinimumNrOfTimestamps() {
		return minimumNrOfTimestamps;
	}

	/**
	 * @param minimumNrOfTimestamps the minimumNrOfTimestamps to set
	 */
	public void setMinimumNrOfTimestamps(int minimumNrOfTimestamps) {
		if (minimumNrOfTimestamps < 0)
			throw new IllegalArgumentException(
					"ImportantTimeStampsPainter: minimumNrOfTimestamps must not be negative");

		this.minimumNrOfTimestamps = minimumNrOfTimestamps;
	}

	/**
	 * Formats a marker's label text, applying the boundary expansion (e.g. "01"
	 * -> "2024-01") up front so callers measure the label they will actually
	 * draw, not the short pre-expansion form.
	 *
	 * <p>
	 * When the marker sits exactly on a boundary of some unit COARSER than
	 * {@code localTimeQuantization} itself -- e.g. a minutes-granularity tick
	 * that happens to land exactly at midnight -- the label escalates to reflect
	 * the COARSEST such boundary reached, not just one level up. Previously only
	 * HOURS-granularity ticks got this treatment (a midnight hour tick jumped
	 * straight to the full date); every other granularity only ever escalated
	 * one level (e.g. a minutes tick at midnight showed a bare "00:00", silently
	 * hiding that a new day -- or month, or year -- had started).
	 */
	private String formatMarkerLabel(Date d, TimeQuantization localTimeQuantization, SimpleDateFormat sdf) {
		TimeQuantization boundary = coarsestBoundaryReached(d, localTimeQuantization);

		if (boundary == localTimeQuantization)
			return sdf.format(d);

		switch (boundary) {
		case YEARS:
			return new SimpleDateFormat("yyyy").format(d);
		case MONTHS:
			return new SimpleDateFormat("yyyy-MM").format(d);
		case DAYS:
			return new SimpleDateFormat("yyyy-MM-dd").format(d);
		case HOURS:
		case MINUTES:
			return new SimpleDateFormat("HH:mm").format(d);
		case SECONDS:
			return new SimpleDateFormat("HH:mm:ss").format(d);
		default:
			return sdf.format(d);
		}
	}

	/**
	 * The coarsest quantization level for which {@code d} sits exactly on that
	 * level's own boundary (midnight, the 1st of the month, or January 1st),
	 * starting the search at {@code from} and walking toward {@code YEARS}.
	 *
	 * <p>
	 * Never returns a level finer than {@code from}: every marker passed in here
	 * was itself generated for quantization {@code from} (see
	 * {@link #calculateTimeAxisMarkersByTimeQuantization}), so it is already
	 * aligned to {@code from}'s own boundary by construction -- there is nothing
	 * finer to detect.
	 */
	private static TimeQuantization coarsestBoundaryReached(Date d, TimeQuantization from) {
		Calendar cal = new GregorianCalendar();
		cal.setTime(d);

		TimeQuantization level = from;

		if (level == TimeQuantization.MILLISECONDS) {
			if (cal.get(Calendar.MILLISECOND) != 0)
				return level;
			level = TimeQuantization.SECONDS;
		}
		if (level == TimeQuantization.SECONDS) {
			if (cal.get(Calendar.SECOND) != 0)
				return level;
			level = TimeQuantization.MINUTES;
		}
		if (level == TimeQuantization.MINUTES) {
			if (cal.get(Calendar.MINUTE) != 0)
				return level;
			level = TimeQuantization.HOURS;
		}
		if (level == TimeQuantization.HOURS) {
			if (cal.get(Calendar.HOUR_OF_DAY) != 0)
				return level;
			level = TimeQuantization.DAYS;
		}
		if (level == TimeQuantization.DAYS) {
			if (cal.get(Calendar.DAY_OF_MONTH) != 1)
				return level;
			level = TimeQuantization.MONTHS;
		}
		if (level == TimeQuantization.MONTHS) {
			if (cal.get(Calendar.MONTH) != 0)
				return level;
			level = TimeQuantization.YEARS;
		}
		return level;
	}

	private List<Long> calculateTimeAxisMarkersByTimeQuantization(Long startTime, Long endTime,
			TimeQuantization timeQuantization) {
		if (endTime <= startTime)
			return new ArrayList<>();

		Calendar start = new GregorianCalendar();
		start.setTimeInMillis(startTime);
		Calendar end = new GregorianCalendar();
		end.setTimeInMillis(endTime);
		List<Long> res = new ArrayList<>();

		if (timeQuantization == TimeQuantization.YEARS) {
			int year = start.get(Calendar.YEAR);
			long ts = new GregorianCalendar(year, 0, 1).getTimeInMillis();
			while (ts < endTime) {
				if (ts > startTime) {
					res.add(ts);
				}
				year++;
				ts = new GregorianCalendar(year, 0, 1).getTimeInMillis();
			}
		} else if (timeQuantization == TimeQuantization.MONTHS) {
			int month = start.get(Calendar.MONTH);
			int year = start.get(Calendar.YEAR);
			long ts = new GregorianCalendar(year, month, 1).getTimeInMillis();
			while (ts < endTime) {
				if (ts > startTime) {
					res.add(ts);
				}
				month++;
				if (month >= 12) {
					month = 0;
					year++;
				}
				ts = new GregorianCalendar(year, month, 1).getTimeInMillis();
			}
		} else if (timeQuantization == TimeQuantization.DAYS) {
			// Calendar.add() (not a fixed 86400000ms step) so a DST transition day
			// (23h or 25h long) still advances exactly one calendar day.
			Calendar cal = new GregorianCalendar(start.get(Calendar.YEAR), start.get(Calendar.MONTH),
					start.get(Calendar.DAY_OF_MONTH));
			long ts = cal.getTimeInMillis();
			while (ts < endTime) {
				if (ts > startTime) {
					res.add(ts);
				}
				cal.add(Calendar.DAY_OF_MONTH, 1);
				ts = cal.getTimeInMillis();
			}
		} else if (timeQuantization == TimeQuantization.HOURS) {
			// Calendar.add() so a DST spring-forward/fall-back hour doesn't shift or
			// duplicate marker positions the way a fixed 3600000ms step would.
			Calendar cal = new GregorianCalendar(start.get(Calendar.YEAR), start.get(Calendar.MONTH),
					start.get(Calendar.DAY_OF_MONTH), start.get(Calendar.HOUR_OF_DAY), 0);
			long ts = cal.getTimeInMillis();
			while (ts < endTime) {
				if (ts > startTime) {
					res.add(ts);
				}
				cal.add(Calendar.HOUR_OF_DAY, 1);
				ts = cal.getTimeInMillis();
			}
		} else if (timeQuantization == TimeQuantization.MINUTES) {
			Calendar cal = new GregorianCalendar(start.get(Calendar.YEAR), start.get(Calendar.MONTH),
					start.get(Calendar.DAY_OF_MONTH), start.get(Calendar.HOUR_OF_DAY), start.get(Calendar.MINUTE));
			long ts = cal.getTimeInMillis();
			while (ts < endTime) {
				if (ts > startTime) {
					res.add(ts);
				}
				cal.add(Calendar.MINUTE, 1);
				ts = cal.getTimeInMillis();
			}
		} else if (timeQuantization == TimeQuantization.SECONDS) {
			Calendar cal = new GregorianCalendar(start.get(Calendar.YEAR), start.get(Calendar.MONTH),
					start.get(Calendar.DAY_OF_MONTH), start.get(Calendar.HOUR_OF_DAY), start.get(Calendar.MINUTE),
					start.get(Calendar.SECOND));
			long ts = cal.getTimeInMillis();
			while (ts < endTime) {
				if (ts > startTime) {
					res.add(ts);
				}
				cal.add(Calendar.SECOND, 1);
				ts = cal.getTimeInMillis();
			}
		} else if (timeQuantization == TimeQuantization.MILLISECONDS) {
			// plain arithmetic step -- unlike the coarser branches above, no calendar
			// irregularity (DST, variable month length, leap seconds) applies below
			// one second, so Calendar.add() buys nothing here
			long ts = startTime;
			while (ts < endTime) {
				if (ts > startTime) {
					res.add(ts);
				}
				ts++;
			}
		} else {
			throw new IllegalArgumentException(
					"TimeSeriesToolsAdvanced#calculateTimeAxisMarkersByTimeQuantization: Given TimeQuantization not supported yet.");
		}

		return res;
	}
}
