package com.github.TKnudsen.infoVisTime.view.painters.interval;

import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.geom.Rectangle2D;
import java.util.List;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;

/**
 * <p>
 * Draws every {@link TimeInterval} as its own horizontal row, stacked by
 * index into equal-height bands across the chart rectangle -- e.g. 100
 * intervals across 100 pixels of height means 100 one-pixel-tall rows.
 * </p>
 *
 * <p>
 * Unlike this package's other painters, which draw an aggregate, per-pixel
 * encoding with no per-interval mark to highlight, this one keeps a 1:1
 * mapping between a visual row and a single {@link TimeInterval} -- so
 * selection can be shown directly: a selected interval's row is drawn in
 * {@link #getSelectionColor()} (the standard infoVis selection blue, inherited
 * from {@link AbstractTimeIntervalsPainter}) instead of its normal paint.
 * </p>
 *
 * @version 1.1 revised in September 2026 -- selection state/color moved up to
 *          {@link AbstractTimeIntervalsPainter}, shared with the other three
 *          painters' own selected-overlap highlighting
 * @since 2026
 */
public class TimeIntervalsGanttPainter extends AbstractTimeIntervalsPainter {

	public TimeIntervalsGanttPainter(long startTime, long endTime, List<TimeInterval> intervals) {
		super(startTime, endTime, intervals);
	}

	public TimeIntervalsGanttPainter(List<TimeInterval> intervals) {
		super(intervals);
	}

	@Override
	protected void drawContent(Graphics2D g2) {
		if (intervals == null || intervals.length == 0)
			return;

		double rowHeight = innerRectangle.getHeight() / intervals.length;
		Paint defaultPaint = getPaint();

		for (int i = 0; i < intervals.length; i++) {
			TimeInterval interval = intervals[i];

			double x0 = getXPixelValue(interval.getStartTime());
			double x1 = getXPixelValue(interval.getEndTime());
			double y = innerRectangle.getMinY() + i * rowHeight;

			g2.setPaint(isSelected(interval) ? getSelectionColor() : defaultPaint);

			Rectangle2D.Double row = new Rectangle2D.Double(Math.min(x0, x1), y, Math.max(1, Math.abs(x1 - x0)),
					Math.max(1, rowHeight));
			g2.fill(row);
		}

		g2.setPaint(defaultPaint);
	}
}
