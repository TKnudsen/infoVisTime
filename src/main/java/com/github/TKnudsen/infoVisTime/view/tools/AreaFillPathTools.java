package com.github.TKnudsen.infoVisTime.view.tools;

import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;

/**
 * Builds a filled {@link Path2D} between two screen-mapped series, or between
 * one series and the bottom of a chart rectangle -- used by multivariate
 * painters that need a custom fill shape beyond what {@link FillAreaTools}'
 * single-series value-banding covers (a quantile band between two derived
 * series, one band per series in a stacked area chart).
 *
 * @since 2026
 */
public final class AreaFillPathTools {

	private AreaFillPathTools() {
		// utility class -- no instances
	}

	/**
	 * Fills the area between two series: traces {@code lowerPoints}
	 * left-to-right then {@code upperPoints} right-to-left, both Y-clamped to
	 * {@code rectangleBounds}, and closes the path.
	 */
	public static Path2D createAreaFillPath(List<Point2D> lowerPoints, List<Point2D> upperPoints,
			Rectangle2D rectangleBounds) {

		Path2D path = new Path2D.Double();
		if (lowerPoints.isEmpty() || upperPoints.isEmpty())
			return path;
		if (lowerPoints.stream().anyMatch(p -> !ViewTransformationTools.isFinitePoint(p))
				|| upperPoints.stream().anyMatch(p -> !ViewTransformationTools.isFinitePoint(p))) {
			List<Point2D> lower = lowerPoints.stream().filter(ViewTransformationTools::isFinitePoint).toList();
			List<Point2D> upper = upperPoints.stream().filter(ViewTransformationTools::isFinitePoint).toList();
			Area area = new Area(createAreaFillPath(lower, upper, rectangleBounds));
			area.intersect(continuousCoverage(lowerPoints, rectangleBounds));
			area.intersect(continuousCoverage(upperPoints, rectangleBounds));
			return new Path2D.Double(area);
		}

		path.moveTo(lowerPoints.get(0).getX(), Math.min(rectangleBounds.getMaxY(),
				Math.max(lowerPoints.get(0).getY(), rectangleBounds.getMinY())));
		for (int i = 1; i < lowerPoints.size(); i++)
			path.lineTo(lowerPoints.get(i).getX(), Math.min(rectangleBounds.getMaxY(),
					Math.max(lowerPoints.get(i).getY(), rectangleBounds.getMinY())));

		for (int i = upperPoints.size() - 1; i >= 0; i--)
			path.lineTo(upperPoints.get(i).getX(), Math.min(rectangleBounds.getMaxY(),
					Math.max(upperPoints.get(i).getY(), rectangleBounds.getMinY())));

		path.closePath();

		return path;
	}

	/** Limits fills to intervals between adjacent finite observations on each boundary. */
	private static Area continuousCoverage(List<Point2D> points, Rectangle2D bounds) {
		Area coverage = new Area();
		for (int i = 1; i < points.size(); i++) {
			Point2D before = points.get(i - 1);
			Point2D after = points.get(i);
			if (ViewTransformationTools.isFinitePoint(before) && ViewTransformationTools.isFinitePoint(after))
				coverage.add(new Area(new Rectangle2D.Double(Math.min(before.getX(), after.getX()), bounds.getMinY(),
						Math.abs(after.getX() - before.getX()), bounds.getHeight())));
		}
		return coverage;
	}

	/**
	 * Fills the area of a single series down to the bottom of
	 * {@code rectangleBounds} -- the standard "area chart to floor" fill.
	 */
	public static Path2D createFillPath(List<Point2D> timeSeriesPoints, Rectangle2D rectangleBounds) {

		List<Point2D> lowerBoundaryPoints = new ArrayList<>();
		lowerBoundaryPoints.add(new Point2D.Double(rectangleBounds.getMinX(), rectangleBounds.getMaxY()));
		lowerBoundaryPoints.add(new Point2D.Double(rectangleBounds.getMaxX(), rectangleBounds.getMaxY()));

		return createAreaFillPath(timeSeriesPoints, lowerBoundaryPoints, rectangleBounds);
	}
}
