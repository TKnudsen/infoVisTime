package com.github.TKnudsen.infoVisTime.view.painters.interval;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;

/**
 * <p>
 * Draws a per-pixel opacity band across the time axis: the more
 * {@link TimeInterval}s overlap at a given point in time, the more opaque the
 * drawn column. A column covered by at least one selected interval is drawn
 * in {@link #getSelectionColor()} instead of its normal paint, opacity
 * unchanged.
 * </p>
 *
 * @version 1.2 revised in September 2026 -- selected-column highlighting
 * @since 2013
 */
public class TimeIntervalsOpacityBendsPainter extends AbstractTimeIntervalsPainter {

	public TimeIntervalsOpacityBendsPainter(long startTime, long endTime, List<TimeInterval> intervals) {
		super(startTime, endTime, intervals);
	}

	public TimeIntervalsOpacityBendsPainter(List<TimeInterval> intervals) {
		super(intervals);
	}

	@Override
	protected void drawContent(Graphics2D g2) {
		Color paintColor = getPaint() instanceof Color ? (Color) getPaint() : Color.BLACK;
		boolean[] selectedOverlap = computePixelHasSelectedOverlap();

		for (int xPos = 0; xPos < pixelColorArray.length; xPos++) {
			if (pixelColorArray[xPos] == 0)
				continue;
			float opacity = 0.1f + ((float) pixelColorArray[xPos] / (float) maxOverlayCount * getMaxAlpha()) * 0.9f;
			Color baseColor = selectedOverlap[xPos] ? getSelectionColor() : paintColor;
			g2.setColor(new Color(baseColor.getColorSpace(), baseColor.getColorComponents(new float[3]),
					Math.min(1.0f, opacity)));
			g2.drawLine(xPos, (int) innerRectangle.getY(), xPos, (int) innerRectangle.getMaxY());
		}
	}
}
