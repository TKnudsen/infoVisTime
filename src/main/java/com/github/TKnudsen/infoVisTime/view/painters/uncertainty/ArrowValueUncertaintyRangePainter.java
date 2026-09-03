package com.github.TKnudsen.infoVisTime.view.painters.uncertainty;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.List;

import com.github.TKnudsen.infoVis.view.visualChannels.ShapeAttributes;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * <p>
 * A {@link ValueUncertaintyRangePainter} that draws each bound as a straight
 * arrow from the main series' point to the bound's point at the same
 * timestamp, rather than as a connected line (see
 * {@link LineChartValueUncertaintyRangePainter} for that alternative).
 * </p>
 *
 * <p>
 * TimeSeriesLib's original drew a curved arrow via a legacy {@code
 * com.JB.toolsLib} geometry utility chain ({@code MathTools}/{@code
 * GeometryTools}) -- but its one real call site always passed a curve rate of
 * {@code 0}, i.e. always drew a straight arrow in practice. Reimplemented
 * here as a plain straight arrow with a standard triangular head, using only
 * {@code java.awt.geom}/{@code Math}, rather than porting an unused curve
 * feature through a legacy dependency chain.
 * </p>
 *
 * <p>
 * Also corrects a bound/color mismatch in the original: there,
 * {@code drawUpperBound} drew arrows to the <em>lower</em> bound's points
 * (using the upper bound's shape attributes), and {@code drawLowerBound} the
 * reverse -- {@link LineChartValueUncertaintyRangePainter}'s sibling
 * implementation (each method draws its own like-named bound) shows that was
 * a copy-paste mismatch, not intentional. Here each method draws its own
 * matching bound and shape attributes.
 * </p>
 *
 * @version 1.0 ported to infoVisTime in 2026 -- the original TimeSeriesLib
 *          class carries no {@code @since}/copyright date of its own, and
 *          none of its package siblings do either, so no original year is
 *          claimed here
 */
public class ArrowValueUncertaintyRangePainter extends ValueUncertaintyRangePainter {

	/** Length, in pixels, of the arrowhead measured back from its tip. */
	private static final float ARROW_LENGTH = 5.0f;

	/** Arrowhead half-width as a fraction of {@link #ARROW_LENGTH}. */
	private static final float ARROW_BREADTH_RATIO = 0.1f;

	public ArrowValueUncertaintyRangePainter(ITimeSeries<? extends Double> timeSeries,
			ITimeSeries<? extends Double> lowerBound, ITimeSeries<? extends Double> upperBound) {
		super(timeSeries, lowerBound, upperBound);
	}

	@Override
	protected void drawUpperBound(Graphics2D g2) {
		drawArrowSeries(g2, upperBoundPoints, getUpperBoundShapeAttributes());
	}

	@Override
	protected void drawLowerBound(Graphics2D g2) {
		drawArrowSeries(g2, lowerBoundPoints, getLowerBoundShapeAttributes());
	}

	private void drawArrowSeries(Graphics2D g2, List<Point2D> targetPoints, ShapeAttributes shapeAttributes) {
		if (shapeAttributes == null || shapeAttributes.getColor() == null)
			return;
		if (timeSeriesScreenData == null || timeSeriesScreenData.isEmpty())
			return;
		if (targetPoints == null || targetPoints.isEmpty())
			return;

		if (timeSeriesScreenData.size() != targetPoints.size()) {
			System.err.println("ArrowValueUncertaintyRangePainter: data inconsistent");
			return;
		}

		Color savedColor = g2.getColor();
		Stroke savedStroke = g2.getStroke();

		g2.setPaint(shapeAttributes.getColor());
		g2.setStroke(shapeAttributes.getStroke());

		for (int i = 0; i < targetPoints.size(); i++)
			drawArrow(g2, timeSeriesScreenData.get(i), targetPoints.get(i));

		g2.setColor(savedColor);
		g2.setStroke(savedStroke);
	}

	/**
	 * Draws a straight line from {@code from} to {@code to} with a filled
	 * triangular arrowhead at {@code to}, oriented along the line itself.
	 */
	private static void drawArrow(Graphics2D g2, Point2D from, Point2D to) {
		double angle = Math.atan2(to.getY() - from.getY(), to.getX() - from.getX());

		g2.draw(new java.awt.geom.Line2D.Double(from, to));

		double halfBreadth = ARROW_LENGTH * ARROW_BREADTH_RATIO;
		double backX = to.getX() - ARROW_LENGTH * Math.cos(angle);
		double backY = to.getY() - ARROW_LENGTH * Math.sin(angle);
		double leftX = backX - halfBreadth * Math.sin(angle);
		double leftY = backY + halfBreadth * Math.cos(angle);
		double rightX = backX + halfBreadth * Math.sin(angle);
		double rightY = backY - halfBreadth * Math.cos(angle);

		Path2D.Double head = new Path2D.Double();
		head.moveTo(to.getX(), to.getY());
		head.lineTo(leftX, leftY);
		head.lineTo(rightX, rightY);
		head.closePath();
		g2.fill(head);
	}
}
