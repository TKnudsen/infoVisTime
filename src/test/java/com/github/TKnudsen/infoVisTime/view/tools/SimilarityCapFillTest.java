package com.github.TKnudsen.infoVisTime.view.tools;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

import org.junit.Test;

import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunction;

/**
 * <p>
 * Checks both threshold crossings of a similarity peak whose neighboring
 * samples lie below the fill boundary.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class SimilarityCapFillTest {
	/**
	 * Verifies that entry and exit crossings form one complete, symmetric cap.
	 */
	@Test
	public void fillsBothSidesOfTheThresholdCrossing() {
		FillAttributes fill = new FillAttributes();
		fill.setFillLevelMin(50.0);
		fill.setFillLevelMax(100.0);
		FillAreaTools.updatePaths(fill, List.of(new Point2D.Double(0, 200), new Point2D.Double(200, 0),
				new Point2D.Double(400, 200)), new Rectangle2D.Double(0, 0, 400, 200), 0.0, 100.0,
				new PositionEncodingFunction(0.0, 100.0, 0.0, 200.0, true), false);
		assertEquals(1, fill.getFillPaths().size());
		assertTrue(fill.getFillPaths().get(0).contains(150, 80));
		assertTrue(fill.getFillPaths().get(0).contains(250, 80));
		assertFalse(fill.getFillPaths().get(0).contains(200, 130));
		assertEquals(100.0, fill.getFillBaseLines().get(0).getX1(), 1e-9);
		assertEquals(300.0, fill.getFillBaseLines().get(0).getX2(), 1e-9);
	}
}
