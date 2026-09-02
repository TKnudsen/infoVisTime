package com.github.TKnudsen.infoVisTime.view.painters.axis;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Stroke;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.Date;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeDuration;
import com.github.TKnudsen.ComplexDataObject.data.time.TimeQuantization;
import com.github.TKnudsen.infoVis.view.interaction.ITooltip;
import com.github.TKnudsen.infoVis.view.painters.axis.AxisCartTools;
import com.github.TKnudsen.infoVis.view.painters.axis.AxisLineAlignment;
import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * <p>
 * A time axis painter that labels ticks at a configurable diagonal angle,
 * snapping the tick step to a nice round number of the axis' own suitable
 * time quantization.
 * </p>
 *
 * @version 1.1 -- labels now scoped to the actual TimeQuantization instead of
 *          a fixed verbose locale string truncated to fit; tick step snapped
 *          to a nice round number; default angle flattened to 25 deg in
 *          September 2026
 * @since 2014
 */
public class TimeAxisPainterDiagonal extends AbstractTimeAxisPainter implements ITooltip {

	// font -- flatter than a "classic" 45-60 deg diagonal label: at the marker
	// spacing this painter is actually used at, this already fits without
	// overlapping, and the flatter angle keeps more of each label on screen
	private double fontAngle = 25;

	public TimeAxisPainterDiagonal(long startTime, long endTime) {
		super(startTime, endTime);
	}

	@Override
	/**
	 * general routine to draw labels and markers for every marker position (was
	 * calculated with every setRectangle()-event).
	 *
	 * @param g2
	 */
	protected void drawAxisLabelsAndMarkers(Graphics2D g2, FontMetrics fm) {
		Color c = g2.getColor();
		Stroke s = g2.getStroke();
		Font f = g2.getFont();

		g2.setStroke(stroke);
		g2.setFont(font);
		// FontMetrics fm = g2.getFontMetrics();

		double angle = -(Math.PI / 2) / (90.0 / (Math.min(fontAngle, 90.0))); // ;
		int spaceHightBetweenAxisAndLegend = 5;

		if (markerPositionsWithLabels == null)
			setAxisWorldCoordinates(rectangle.getMinX(), rectangle.getMaxX());

		double distBetweenTwoLegendStrings = 0;
		if (markerPositionsWithLabels.size() > 1)
			distBetweenTwoLegendStrings = markerPositionsWithLabels.get(1).getKey()
					- markerPositionsWithLabels.get(0).getKey();

		double x = Double.NaN;
		for (Entry<Double, String> entry : this.markerPositionsWithLabels) {
			x = entry.getKey();

			// draw marker
			g2.setColor(color);
//			if (axisLineAlignment.equals(AxisLineAlignment.TOP))
//				DisplayTools.drawLine(g2, x, rectangle.getMinY() + markerLineWidth, x, rectangle.getMinY());
//			else
//				DisplayTools.drawLine(g2, x, rectangle.getMaxY() - markerLineWidth, x, rectangle.getMaxY());
			if (axisLineAlignment.equals(AxisLineAlignment.TOP))
				DisplayTools.drawLine(g2, (float) x, (float) (rectangle.getMinY() + markerLineWidth), (float) x,
						(float) rectangle.getMinY());
			else
				DisplayTools.drawLine(g2, (float) x, (float) (rectangle.getMaxY() - markerLineWidth), (float) x,
						(float) rectangle.getMaxY());

			String string = entry.getValue();

			// draw label
			if (drawLabels) {
				g2.setColor(fontColor);
				if (fontAngle < Math.abs(10))
					while ((fm.stringWidth(string) > distBetweenTwoLegendStrings
							|| fm.stringWidth(string) > (1 / Math.abs(Math.sin(angle)))
									* (rectangle.getHeight() - spaceHightBetweenAxisAndLegend))
							&& string.length() > 0)
						string = string.substring(0, string.length() - 1);
				else
					while (fm.stringWidth(string) > (1 / Math.abs(Math.sin(angle))
							* (rectangle.getHeight() - spaceHightBetweenAxisAndLegend)) && string.length() > 0)
						string = string.substring(0, string.length() - 1);

				// what a hack...
				double xOffset = 0;
				double yOffset = spaceHightBetweenAxisAndLegend;
				if (angle == 0) {
					xOffset = -fm.stringWidth(string) / 2.0;
				} else {
					xOffset = -Math.abs(Math.cos(angle)) * fm.stringWidth(string) * 0.80
							+ Math.abs(Math.sin(angle)) * Math.abs(Math.sin(angle)) * getFontSize() / 2 - 1;
					yOffset += (Math.abs(Math.sin(angle)) * fm.stringWidth(string) * 0.88);
				}
				if (axisLineAlignment.equals(AxisLineAlignment.BOTTOM)) {
					xOffset += fm.stringWidth(string) * 0.5;
					yOffset -= 2 * markerLineWidth;
				}

				if (angle == 0)
					DisplayTools.drawRotatedString(g2, string, (float) (x + xOffset),
							(float) (rectangle.getY() + getFontSize() + yOffset), angle);
				else {
					DisplayTools.drawRotatedString(g2, string, (float) (x + xOffset),
							(float) (rectangle.getY() + getFontSize() + yOffset), angle);
				}
			}
		}

		g2.setFont(f);
		g2.setStroke(s);
		g2.setColor(c);
	}

	@Override
	protected void calculateMarkerPositions(double minPixel, double maxPixel, double markerCount) {
		this.markerPositionsWithLabels = new CopyOnWriteArrayList<Entry<Double, String>>();

		double width = maxPixel - minPixel;
//		double markerCount = Math.max(2, Math.abs(width) / (double) markerDistanceInPixels);

		// first: find a suitable quantization
		long suitableTimeInterval = (long) (Math.abs(getEndTime() - getStartTime()) / markerCount);

		TimeQuantization timeQuantization = TimeSeriesTools.calculateSuitableTimeQuantization(suitableTimeInterval);
		double rawUnits = (suitableTimeInterval) / (double) new TimeDuration(timeQuantization, 1).getDuration();
		// Snapped to a "nice" round number of units, same as the other axis painters
		// in this package -- see DurationAxisPainter for why a plain round() produces
		// arbitrary, hard-to-read step sizes.
		long var = Math.max(1, (long) AxisCartTools.suggestMeaningfulValueIntervalLinear(rawUnits));
		TimeDuration finalTSI = new TimeDuration(timeQuantization, var);
		// then: iterate over the x-axis and place smart date legends
		long current = Math.min(getStartTime(), getEndTime());
		Date d = TimeSeriesTools.getDateAfterStartTimeAccordingToPatternInterval(current, finalTSI);
		if (d == null) {
			return;
		}
		current = d.getTime();
		// Scoped to what timeQuantization actually needs -- previously every label
		// used the same verbose, locale-dependent Date.toLocaleString() regardless of
		// granularity (e.g. "Sep 1, 2026, 2:00:00 AM"), and the diagonal renderer's
		// truncation then chopped it down to fit the available diagonal space,
		// cutting from the END -- i.e. cutting the time-of-day first. For a
		// HOURS/MINUTES-level axis that meant every visible tick within the same
		// calendar day rendered as the SAME truncated date-only string, silently
		// discarding exactly the information that distinguished one tick from the
		// next.
		SimpleDateFormat sdf = labelFormat(timeQuantization);
		while (current <= Math.max(getStartTime(), getEndTime())) {
			double x = ((current - Math.min(getStartTime(), getEndTime()))
					/ (double) Math.abs(getStartTime() - getEndTime())) * width;
			markerPositionsWithLabels
					.add(new AbstractMap.SimpleEntry<Double, String>(minPixel + x, sdf.format(new Date(current))));
			current += finalTSI.getDuration();
		}
	}

	private static SimpleDateFormat labelFormat(TimeQuantization timeQuantization) {
		switch (timeQuantization) {
		case MILLISECONDS:
			return new SimpleDateFormat("HH:mm:ss.SSS");
		case SECONDS:
			return new SimpleDateFormat("HH:mm:ss");
		case MINUTES:
			return new SimpleDateFormat("HH:mm");
		case HOURS:
			return new SimpleDateFormat("MM-dd HH:mm");
		case DAYS:
			return new SimpleDateFormat("yyyy-MM-dd");
		case YEARS:
			return new SimpleDateFormat("yyyy");
		default:
			return new SimpleDateFormat("yyyy-MM-dd HH:mm");
		}
	}

	public long getLongDateAt(Point p) {
		try {
			double x1 = p.x - this.rectangle.getX();
			long x2 = this.getEndTime() - getStartTime();
			double x3 = rectangle.getWidth();
			long r = (long) (x1 * x2 / x3) + getStartTime();
			return r;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return -1;
	}

	public double getPointAt(long val) {
		long x1 = val - getStartTime();
		double x2 = rectangle.getWidth();
		long x3 = this.getEndTime() - getStartTime();
		double r = (x1 * x2 / x3) + rectangle.getX();
		return r;
	}

	public void setFontAngle(double fontAngle) {
		this.fontAngle = fontAngle;
	}

	public double getFontAngle() {
		return fontAngle;
	}
}
