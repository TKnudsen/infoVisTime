package com.github.TKnudsen.infoVisTime.view.painters.interval;

import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.geom.GeneralPath;
import java.util.List;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;

/**
 * <p>
 * Draws a filled histogram of per-pixel {@link TimeInterval} overlap counts
 * across the time axis, baselined at zero.
 * </p>
 *
 * <p>
 * Drawn directly (one small fill trapezoid plus one line, per adjacent pixel
 * pair) rather than through an internal composed {@code TimeSeriesPainter},
 * since a segment covered by at least one selected interval needs to be drawn
 * -- fill and line both -- in {@link #getSelectionColor()} independently of
 * its neighbors; a composed painter fills and strokes its whole area/line in
 * one paint each, with no per-segment hook to plug that into. Drawing
 * directly with plain pixel indices as coordinates also sidesteps the
 * previous approach's identity-mapping trick (pinning the internal painter's
 * owned axis world range to the rectangle's own pixel bounds) entirely --
 * there is no separate world/pixel translation left to keep in sync at all.
 * </p>
 *
 * @version 2.1 revised in September 2026 -- fill now highlights per segment
 *          too, not just the line
 * @since 2013
 */
public class TimeIntervalsHistogramPainter extends AbstractTimeIntervalsPainter {

	private int firstNonZeroIndex = -1;
	private int lastNonZeroIndex = -1;

	public TimeIntervalsHistogramPainter(long startTime, long endTime, List<TimeInterval> intervals) {
		super(startTime, endTime, intervals);
	}

	public TimeIntervalsHistogramPainter(List<TimeInterval> intervals) {
		super(intervals);
	}

	@Override
	protected void refreshVisualization() {
		firstNonZeroIndex = -1;
		lastNonZeroIndex = -1;

		for (int i = 0; i < pixelColorArray.length; i++)
			if (pixelColorArray[i] > 0) {
				if (firstNonZeroIndex == -1)
					firstNonZeroIndex = i;
				lastNonZeroIndex = i;
			}
	}

	@Override
	protected void drawContent(Graphics2D g2) {
		if (firstNonZeroIndex == -1)
			return;

		double baselineY = innerRectangle.getMaxY();
		double scale = innerRectangle.getHeight() / Math.max(1, maxOverlayCount);

		Paint savedPaint = g2.getPaint();
		boolean[] selectedOverlap = computePixelHasSelectedOverlap();

		for (int i = firstNonZeroIndex; i <= lastNonZeroIndex; i++) {
			int next = Math.min(i + 1, lastNonZeroIndex);
			double y0 = baselineY - pixelColorArray[i] * scale;
			double y1 = baselineY - pixelColorArray[next] * scale;

			Paint segmentPaint = selectedOverlap[i] || selectedOverlap[next] ? getSelectionColor() : getPaint();

			GeneralPath segmentFill = new GeneralPath();
			segmentFill.moveTo(i, baselineY);
			segmentFill.lineTo(i, y0);
			segmentFill.lineTo(i + 1, y1);
			segmentFill.lineTo(i + 1, baselineY);
			segmentFill.closePath();

			g2.setPaint(segmentPaint);
			g2.fill(segmentFill);
			g2.drawLine(i, (int) y0, i + 1, (int) y1);
		}

		g2.setPaint(savedPaint);
	}
}
