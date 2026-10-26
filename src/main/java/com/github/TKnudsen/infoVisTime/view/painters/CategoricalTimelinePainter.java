package com.github.TKnudsen.infoVisTime.view.painters;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Objects;
import java.util.function.IntFunction;

import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVisTime.view.tools.FrameTimelineGeometry;

/**
 * <p>
 * Draws contiguous categorical frame intervals with shared frame geometry.
 * A null color leaves the view background visible. Category providers should
 * expose a stable snapshot for the duration of a draw call.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public final class CategoricalTimelinePainter extends ChartPainter {

	private final int frameCount;
	private final IntFunction<?> categories;
	private final IntFunction<Color> colors;

	/**
	 * Creates a model-independent categorical timeline painter.
	 *
	 * @param frameCount number of ordered frames; zero produces an empty timeline
	 * @param categories category key for each frame
	 * @param colors fill color for each frame, or null for an unfilled interval
	 */
	public CategoricalTimelinePainter(int frameCount, IntFunction<?> categories, IntFunction<Color> colors) {
		if (frameCount < 0) {
			throw new IllegalArgumentException("Frame count cannot be negative.");
		}
		this.frameCount = frameCount;
		this.categories = Objects.requireNonNull(categories);
		this.colors = Objects.requireNonNull(colors);
	}

	/** Draws complete frame cells, grouping adjacent frames with equal category values. */
	@Override
	public void draw(Graphics2D graphics) {
		if (getRectangle() == null || getRectangle().isEmpty()) {
			return;
		}
		Color previous = graphics.getColor();
		try {
			int start = 0;
			while (start < frameCount) {
				Object category = categories.apply(start);
				Color color = colors.apply(start);
				int end = start + 1;
				while (end < frameCount && Objects.equals(category, categories.apply(end))
						&& Objects.equals(color, colors.apply(end))) {
					end++;
				}
				if (color != null) {
					int left = FrameTimelineGeometry.boundary(getRectangle(), frameCount, start);
					int right = FrameTimelineGeometry.boundary(getRectangle(), frameCount, end);
					graphics.setColor(color);
					graphics.fillRect(left, (int) getRectangle().getY(), right - left,
							(int) getRectangle().getHeight());
				}
				start = end;
			}
		} finally {
			graphics.setColor(previous);
		}
	}
}
