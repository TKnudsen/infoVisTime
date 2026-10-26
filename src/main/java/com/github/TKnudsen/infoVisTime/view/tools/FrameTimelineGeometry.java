package com.github.TKnudsen.infoVisTime.view.tools;

import java.awt.geom.Rectangle2D;

/**
 * <p>
 * Shared geometry for frame-aligned categorical intervals and frame selection.
 * Each frame occupies one equal-width cell, including the final frame.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public final class FrameTimelineGeometry {

	/** Prevents utility construction. */
	private FrameTimelineGeometry() {
	}

	/**
	 * Maps a cell boundary to a pixel, using the same rounding for adjacent cells.
	 *
	 * @param rectangle timeline drawing bounds
	 * @param frameCount number of frames
	 * @param boundary boundary index between zero and frameCount
	 * @return horizontal pixel coordinate
	 */
	public static int boundary(Rectangle2D rectangle, int frameCount, int boundary) {
		return (int) rectangle.getX()
				+ (int) (Math.max(0, Math.min(frameCount, boundary)) * rectangle.getWidth() / Math.max(1, frameCount));
	}

	/**
	 * Selects the cell under the pointer and clamps positions outside the timeline.
	 *
	 * @param rectangle timeline drawing bounds
	 * @param frameCount number of frames
	 * @param x pointer coordinate
	 * @return frame index, or -1 for an empty timeline
	 */
	public static int frameAt(Rectangle2D rectangle, int frameCount, double x) {
		if (frameCount <= 0) {
			return -1;
		}
		return Math.max(0, Math.min(frameCount - 1,
				(int) ((x - rectangle.getX()) * frameCount / Math.max(1, rectangle.getWidth()))));
	}

	/**
	 * Places a coordinated frame cursor at the center of its categorical cell.
	 *
	 * @param rectangle timeline drawing bounds
	 * @param frameCount number of frames
	 * @param frame frame index
	 * @return horizontal center coordinate
	 */
	public static int center(Rectangle2D rectangle, int frameCount, int frame) {
		return (boundary(rectangle, frameCount, frame) + boundary(rectangle, frameCount, frame + 1)) / 2;
	}
}
