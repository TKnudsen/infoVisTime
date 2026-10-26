package com.github.TKnudsen.infoVisTime.view.painters;

import static org.junit.Assert.assertEquals;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.github.TKnudsen.infoVisTime.view.tools.FrameTimelineGeometry;

/**
 * <p>
 * Checks shared categorical frame boundaries, transparent gaps and edge cases.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class CategoricalTimelinePainterTest {

	/** Covers null gaps, equal category values and the final frame cell. */
	@Test
	public void intervalsAndHitTestingShareEveryCellBoundary() {
		Rectangle2D bounds = new Rectangle2D.Double(5, 0, 100, 20);
		List<String> labels = Arrays.asList(new String("A"), new String("A"), null, "B");
		BufferedImage image = new BufferedImage(110, 20, BufferedImage.TYPE_INT_RGB);
		var graphics = image.createGraphics();
		graphics.setColor(Color.DARK_GRAY);
		graphics.fillRect(0, 0, 110, 20);
		CategoricalTimelinePainter painter = new CategoricalTimelinePainter(4, labels::get,
				frame -> labels.get(frame) == null ? null : labels.get(frame).equals("A") ? Color.RED : Color.BLUE);
		painter.setRectangle(bounds);
		painter.draw(graphics);
		graphics.dispose();
		assertEquals(Color.RED.getRGB(), image.getRGB(54, 10));
		assertEquals(Color.DARK_GRAY.getRGB(), image.getRGB(55, 10));
		assertEquals(Color.BLUE.getRGB(), image.getRGB(104, 10));
		for (int frame = 0; frame < 4; frame++) {
			assertEquals(frame, FrameTimelineGeometry.frameAt(bounds, 4,
					FrameTimelineGeometry.center(bounds, 4, frame)));
		}
		assertEquals(0, FrameTimelineGeometry.frameAt(bounds, 4, -100));
		assertEquals(3, FrameTimelineGeometry.frameAt(bounds, 4, 1000));
	}

	/** A one-frame recording fills its full width; an empty view has no frame. */
	@Test
	public void supportsSingleFrameAndEmptyTimelines() {
		Rectangle2D bounds = new Rectangle2D.Double(0, 0, 10, 10);
		BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
		var graphics = image.createGraphics();
		CategoricalTimelinePainter painter = new CategoricalTimelinePainter(1, frame -> "A", frame -> Color.RED);
		painter.setRectangle(bounds);
		painter.draw(graphics);
		graphics.dispose();
		assertEquals(Color.RED.getRGB(), image.getRGB(9, 5));
		assertEquals(0, FrameTimelineGeometry.frameAt(bounds, 1, 5));
		assertEquals(-1, FrameTimelineGeometry.frameAt(bounds, 0, 5));
	}
}
