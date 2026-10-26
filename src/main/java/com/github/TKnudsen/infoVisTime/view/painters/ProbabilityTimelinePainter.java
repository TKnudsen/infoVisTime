package com.github.TKnudsen.infoVisTime.view.painters;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;

import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVisTime.view.tools.FrameTimelineGeometry;

/**
 * <p>Paints categorical probability areas over ordered frames. Height above the
 * bottom baseline represents probability from zero to one. Adjacent centers are
 * connected linearly only within the same category and color. Category changes
 * occur at the shared frame-cell boundary. Null colors and invalid or unknown
 * probabilities leave gaps; missing values never imply certainty.</p>
 *
 * <p>Providers must expose a stable snapshot while drawing. This painter neither
 * interprets classifier models nor calculates uncertainty measures. Coordinates
 * use float paths; drawing preserves the caller's graphics state.</p>
 *
 * @version 1.0
 * @since 2026
 */
public final class ProbabilityTimelinePainter extends ChartPainter {

	private final int frameCount;
	private final IntFunction<?> categories;
	private final IntFunction<Color> colors;
	private final IntToDoubleFunction probabilities;

	/**
	 * Creates a model-independent probability timeline.
	 * @param frameCount number of equally spaced frames; zero draws nothing
	 * @param categories category identity for each frame
	 * @param colors fill color per frame; null means no area
	 * @param probabilities values in [0, 1]; nonfinite or out-of-range values draw gaps
	 * @throws IllegalArgumentException if frameCount is negative
	 * @throws NullPointerException if a provider is null
	 */
	public ProbabilityTimelinePainter(int frameCount, IntFunction<?> categories, IntFunction<Color> colors,
			IntToDoubleFunction probabilities) {
		if (frameCount < 0) {
			throw new IllegalArgumentException("Frame count cannot be negative.");
		}
		this.frameCount = frameCount;
		this.categories = Objects.requireNonNull(categories);
		this.colors = Objects.requireNonNull(colors);
		this.probabilities = Objects.requireNonNull(probabilities);
	}

	/** Draws clipped areas without connecting across missing values or category boundaries. */
	@Override
	public void draw(Graphics2D graphics) {
		if (frameCount == 0 || getRectangle() == null || getRectangle().isEmpty()) {
			return;
		}
		Graphics2D area = (Graphics2D) graphics.create();
		try {
			area.clip(getRectangle());
			int start = 0;
			while (start < frameCount) {
				Color color = colors.apply(start);
				double probability = probabilities.applyAsDouble(start);
				if (color == null || !valid(probability)) {
					start++;
					continue;
				}
				Object category = categories.apply(start);
				float bottom = (float) getRectangle().getMaxY();
				float left = FrameTimelineGeometry.boundary(getRectangle(), frameCount, start);
				Path2D.Float path = new Path2D.Float();
				path.moveTo(left, bottom);
				path.lineTo(left, y(probability));
				path.lineTo(FrameTimelineGeometry.center(getRectangle(), frameCount, start), y(probability));
				int end = start + 1;
				while (end < frameCount && Objects.equals(category, categories.apply(end))
						&& Objects.equals(color, colors.apply(end))) {
					double next = probabilities.applyAsDouble(end);
					if (!valid(next)) {
						break;
					}
					probability = next;
					path.lineTo(FrameTimelineGeometry.center(getRectangle(), frameCount, end), y(probability));
					end++;
				}
				float right = FrameTimelineGeometry.boundary(getRectangle(), frameCount, end);
				path.lineTo(right, y(probability));
				path.lineTo(right, bottom);
				path.closePath();
				area.setColor(color);
				area.fill(path);
				start = end;
			}
		} finally {
			area.dispose();
		}
	}

	/** Converts unit probability into height above the timeline baseline. */
	private float y(double probability) {
		return (float) (getRectangle().getMaxY() - probability * getRectangle().getHeight());
	}

	/** Unknown and invalid values are gaps rather than confident predictions. */
	private static boolean valid(double probability) {
		return Double.isFinite(probability) && probability >= 0 && probability <= 1;
	}
}
