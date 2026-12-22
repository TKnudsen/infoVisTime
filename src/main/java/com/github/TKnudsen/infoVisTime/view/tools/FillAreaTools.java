package com.github.TKnudsen.infoVisTime.view.tools;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.YAxisNumericalPainter;
import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.infoVis.view.visualChannels.position.IPositionEncodingFunction;

/**
 * Utility class for computing and rendering filled area regions beneath a time
 * series line.
 *
 * <p>
 * Responsibilities are split into two independent concerns:
 * <ul>
 * <li>{@link #updatePaths} -- pure computation: given screen-space points and
 * fill configuration, computes {@link Path2D} fill shapes and baseline
 * {@link Line2D} segments. No {@link Graphics2D} dependency.</li>
 * <li>{@link #draw} -- pure rendering: draws pre-computed paths and baselines
 * onto a graphics context. No path computation.</li>
 * </ul>
 *
 * <p>
 * Typical call sequence:
 * <ol>
 * <li>Call {@link #updatePaths} whenever screen layout changes (i.e. inside
 * {@code setRectangle()}).</li>
 * <li>Call {@link #draw} on every paint cycle.</li>
 * </ol>
 *
 * <p>
 * Coordinate conventions (non-flipped axis, the standard case):
 * <ul>
 * <li>Screen Y increases downward.</li>
 * <li>Higher data values map to smaller Y pixel values (higher on screen).</li>
 * <li>{@code floorPx} -- pixel Y of the lower data boundary
 * ({@code fillNiveauMin}). Numerically larger (lower on screen).</li>
 * <li>{@code ceilPx} -- pixel Y of the upper data boundary
 * ({@code fillNiveauMax}). Numerically smaller (higher on screen).</li>
 * <li>A point is in-band when {@code ceilPx <= ys <= floorPx}.</li>
 * </ul>
 *
 * <p>
 * Thread safety: this class holds no state. All state is held in the
 * {@link FillAttributes} objects passed in by the caller. Thread safety is the
 * caller's responsibility.
 *
 * @author Juergen Bernard, refactored for single responsibility
 * @version 1.0 created in May 2026
 */
public final class FillAreaTools {

	/** Tolerance used when interpolating crossing points near band edges. */
	private static final double CROSSING_EPSILON = 1e-6;

	private FillAreaTools() {
		// utility class -- no instances
	}

	// -------------------------------------------------------------------------
	// Computation
	// -------------------------------------------------------------------------

	/**
	 * Computes fill paths and baseline segments for a single {@link FillAttributes}
	 * band and stores them back into the {@code fillAttributes} object.
	 *
	 * <p>
	 * The method walks the pre-mapped screen points and builds {@link Path2D}
	 * polygons for every contiguous run of points that falls within the fill band
	 * defined by {@code fillAttributes}. Segment crossings at the lower and upper
	 * band boundaries are linearly interpolated so that filled areas align
	 * precisely with the threshold levels.
	 *
	 * <p>
	 * Division-by-zero at horizontal segment crossings is handled: if two adjacent
	 * points share the same Y value exactly at a boundary, the crossing is placed
	 * at the earlier point's X without interpolation.
	 *
	 * @param fillAttributes band configuration and output target; must not be
	 *                       {@code null}
	 * @param screenPoints   pre-mapped screen-space points for the time series;
	 *                       {@code null} or empty is silently ignored
	 * @param chartRect      the visible chart rectangle in screen space; used to
	 *                       clip fill paths to the drawable area; must not be
	 *                       {@code null}
	 * @param yAxisPainter   provides the position encoding function and axis
	 *                       orientation; must not be {@code null}
	 * @param allowOutside   when {@code false}, Y values are clamped to the chart
	 *                       rectangle before path construction
	 */
	public static void updatePaths(FillAttributes fillAttributes, List<Point2D> screenPoints, Rectangle2D chartRect,
			YAxisNumericalPainter<?> yAxisPainter, boolean allowOutside) {

		Objects.requireNonNull(yAxisPainter, "yAxisPainter must not be null");

		updatePaths(fillAttributes, screenPoints, chartRect, yAxisPainter.getMinValue().doubleValue(),
				yAxisPainter.getMaxValue().doubleValue(), yAxisPainter.getPositionEncodingFunction(), allowOutside);
	}

	/**
	 * Same as
	 * {@link #updatePaths(FillAttributes, List, Rectangle2D, YAxisNumericalPainter, boolean)},
	 * but takes the axis range and position encoding directly instead of a
	 * {@link YAxisNumericalPainter} -- for callers (e.g. a painter that holds
	 * these as raw fields rather than wrapping them in an axis painter of its
	 * own).
	 *
	 * @param axisMin           the axis' lower data value, used when
	 *                          {@link FillAttributes#getFillLevelMin()} is
	 *                          {@code NaN}
	 * @param axisMax           the axis' upper data value, used when
	 *                          {@link FillAttributes#getFillLevelMax()} is
	 *                          {@code NaN}
	 * @param yPositionEncoding maps a data value to its screen Y pixel
	 */
	public static void updatePaths(FillAttributes fillAttributes, List<Point2D> screenPoints, Rectangle2D chartRect,
			double axisMin, double axisMax, IPositionEncodingFunction yPositionEncoding, boolean allowOutside) {

		Objects.requireNonNull(fillAttributes, "fillAttributes must not be null");
		Objects.requireNonNull(chartRect, "chartRect must not be null");
		Objects.requireNonNull(yPositionEncoding, "yPositionEncoding must not be null");

		List<Path2D> fillPaths = new ArrayList<>();
		List<Line2D> fillBaseLines = new ArrayList<>();

		if (screenPoints == null || screenPoints.isEmpty()) {
			fillAttributes.setFillPaths(fillPaths);
			fillAttributes.setFillBaseLines(fillBaseLines);
			return;
		}

		// --- resolve band boundaries in pixel space ---
		// floorPx: pixel Y of the lower data boundary (fillNiveauMin)
		// ceilPx: pixel Y of the upper data boundary (fillNiveauMax)
		double floorPx = resolveFloorPx(fillAttributes, axisMin, yPositionEncoding);
		double ceilPx = resolveCeilPx(fillAttributes, axisMax, yPositionEncoding);

		// clamp both boundaries to the visible chart area so paths always
		// close within the rectangle, even when band levels are outside the axis range
		floorPx = Math.max(chartRect.getMinY(), Math.min(chartRect.getMaxY(), floorPx));
		ceilPx = Math.max(chartRect.getMinY(), Math.min(chartRect.getMaxY(), ceilPx));

		// --- walk points, accumulating fill paths ---
		Path2D currentPath = null;
		Point2D pathStartPoint = null;
		Point2D lastPoint = null;

		for (int i = 0; i < screenPoints.size(); i++) {
			Point2D point = screenPoints.get(i);
			if (!ViewTransformationTools.isFinitePoint(point)) {
				if (currentPath != null && lastPoint != null) {
					closePath(currentPath, lastPoint.getX(), floorPx, pathStartPoint.getX());
					fillPaths.add(currentPath);
					fillBaseLines.add(baseline(pathStartPoint, lastPoint.getX(), floorPx));
					currentPath = null;
				}
				lastPoint = null;
				continue;
			}
			boolean isLast = (i == screenPoints.size() - 1);

			double xs = point.getX();
			double ys = allowOutside ? point.getY() : clampY(point.getY(), chartRect);

			boolean inBand = isInBand(ys, floorPx, ceilPx);
			// Strictly greater, not >= -- the chart's X-axis range is initialized from
			// the series' own first/last timestamp (see
			// TimeSeriesUnivariatePainter's constructor), so the genuine final point
			// of every series maps to exactly chartRect.getMaxX(). >= misclassified
			// that expected, on-boundary terminal point as "beyond the edge", so it
			// fell into the else-branch below and never got lineTo()'d into the path
			// -- the fill polygon jumped straight from the second-to-last point down
			// to the floor, skipping the true last height entirely. That was the
			// "last time stamp doesn't fill correctly" bug: it fired on every chart's
			// right edge, every time, because every chart's last point sits exactly
			// on this boundary by construction. Only a point that's genuinely past
			// the visible edge (e.g. during interactive zoom/pan, where the mapped X
			// can legitimately exceed the rectangle) should be excluded here.
			boolean beyondRightEdge = xs > chartRect.getMaxX();
			
			if (inBand && !beyondRightEdge) {
				if (currentPath == null) {
					double startX = xs;
					if (lastPoint != null && (floorPx > ceilPx ? lastPoint.getY() > floorPx
							: lastPoint.getY() < floorPx)) {
						startX = interpolateCrossingX(xs, ys, lastPoint, floorPx);
					}
					startX = Math.max(chartRect.getMinX(), startX);
				    currentPath = new Path2D.Double();
				    currentPath.moveTo(startX, floorPx);
				    pathStartPoint = new Point2D.Double(startX, floorPx);
				}

				double plotY = floorPx > ceilPx ? Math.max(ys, ceilPx) // flipped axis
						: Math.min(ys, ceilPx); // non-flipped
				currentPath.lineTo(xs, plotY);

				if (isLast) {
					closePath(currentPath, xs, floorPx, pathStartPoint.getX());
					fillPaths.add(currentPath);
					fillBaseLines.add(baseline(pathStartPoint, xs, floorPx));
					currentPath = null;
				}

			} else {
				// point is outside the band or past the right chart edge
				if (currentPath != null) {
					double closeX = beyondRightEdge ? chartRect.getMaxX()
							: interpolateCrossingX(xs, ys, lastPoint, floorPx);
					closePath(currentPath, closeX, floorPx, pathStartPoint.getX());

					fillPaths.add(currentPath);
					fillBaseLines.add(baseline(pathStartPoint, closeX, floorPx));
					currentPath = null;
				}
			}

			lastPoint = new Point2D.Double(xs, ys);
		}


		fillAttributes.setFillPaths(fillPaths);
		fillAttributes.setFillBaseLines(fillBaseLines);
	}

	// -------------------------------------------------------------------------
	// Rendering
	// -------------------------------------------------------------------------

	/**
	 * Renders pre-computed fill areas and optional baselines onto {@code g2}.
	 *
	 * <p>
	 * This method only reads from {@code fillAttributes}; it never modifies it. The
	 * graphics context's stroke is restored to its original value after drawing.
	 *
	 * @param g2             the graphics context; must not be {@code null}
	 * @param fillAttributes the band to draw; must not be {@code null}
	 * @param drawBaseline   when {@code true}, the fill baseline is drawn as a
	 *                       dashed line
	 * @param baselineColor  color used for the baseline; ignored when
	 *                       {@code drawBaseline} is {@code false}; may be
	 *                       {@code null} (baseline skipped)
	 */
	public static void draw(Graphics2D g2, FillAttributes fillAttributes, boolean drawBaseline, Color baselineColor) {

		Objects.requireNonNull(g2, "g2 must not be null");
		Objects.requireNonNull(fillAttributes, "fillAttributes must not be null");

		Stroke savedStroke = g2.getStroke();
		try {
			drawFillPaths(g2, fillAttributes);
			if (drawBaseline && baselineColor != null)
				drawBaseLines(g2, fillAttributes, baselineColor);
		} finally {
			g2.setStroke(savedStroke);
		}
	}

	// -------------------------------------------------------------------------
	// Private helpers -- computation
	// -------------------------------------------------------------------------

	/**
	 * Resolves the pixel Y of the band's lower data boundary (floor).
	 *
	 * <p>
	 * The floor corresponds to {@code fillNiveauMin}. If not configured (NaN), the
	 * axis minimum is used. In a non-flipped axis this maps to a numerically larger
	 * Y pixel (lower on screen).
	 *
	 * @param fillAttributes    band configuration
	 * @param axisMin           the axis' lower data value
	 * @param yPositionEncoding maps a data value to its screen Y pixel
	 * @return floor in pixel space
	 */
	private static double resolveFloorPx(FillAttributes fillAttributes, double axisMin,
			IPositionEncodingFunction yPositionEncoding) {

		double floorData = Double.isNaN(fillAttributes.getFillLevelMin()) ? axisMin
				: Math.max(axisMin, fillAttributes.getFillLevelMin());
		return yPositionEncoding.apply(floorData);
	}

	/**
	 * Resolves the pixel Y of the band's upper data boundary (ceiling).
	 *
	 * <p>
	 * The ceiling corresponds to {@code fillNiveauMax}. If not configured (NaN),
	 * the axis maximum is used. In a non-flipped axis this maps to a numerically
	 * smaller Y pixel (higher on screen).
	 *
	 * @param fillAttributes    band configuration
	 * @param axisMax           the axis' upper data value
	 * @param yPositionEncoding maps a data value to its screen Y pixel
	 * @return ceiling in pixel space
	 */
	private static double resolveCeilPx(FillAttributes fillAttributes, double axisMax,
			IPositionEncodingFunction yPositionEncoding) {

		double ceilData = Double.isNaN(fillAttributes.getFillLevelMax()) ? axisMax
				: Math.min(axisMax, fillAttributes.getFillLevelMax());
		return yPositionEncoding.apply(ceilData);
	}

	/**
	 * Returns {@code true} when {@code ys} falls within the band.
	 *
	 * <p>
	 * Non-flipped axis: ceilPx &lt; floorPx (ceiling is higher on screen = smaller
	 * Y). In-band when {@code ceilPx <= ys <= floorPx}.
	 *
	 * <p>
	 * Flipped axis: floorPx &lt; ceilPx. In-band when
	 * {@code floorPx <= ys <= ceilPx}.
	 *
	 * @param ys      screen Y of the data point
	 * @param floorPx pixel Y of the lower data boundary
	 * @param ceilPx  pixel Y of the upper data boundary
	 * @return {@code true} if the point is within the band
	 */
	private static boolean isInBand(double ys, double floorPx, double ceilPx) {
		// a point is "active" for this band when it is at or above the floor
		// (regardless of whether it exceeds the ceiling -- ceiling is handled by
		// clamping)
		double lo = Math.min(floorPx, ceilPx);
		double hi = Math.max(floorPx, ceilPx);
		// active when ys is on the "filled" side of the floor
		// for flipped axis (floorPx > ceilPx): ys <= floorPx
		// i.e. ys is anywhere from floor upward (smaller pixel = higher on screen)
		return floorPx > ceilPx ? ys <= hi // flipped: active when ys <= floorPx
				: ys >= lo; // non-flipped: active when ys >= floorPx
	}

	/**
	 * Clamps a Y value to the vertical extent of {@code chartRect}.
	 *
	 * @param y         the Y value to clamp
	 * @param chartRect the chart bounds
	 * @return the clamped value
	 */
	private static double clampY(double y, Rectangle2D chartRect) {
		return Math.max(chartRect.getMinY(), Math.min(chartRect.getMaxY(), y));
	}

	/**
	 * Clamps a screen Y to the band ceiling so the fill does not extend beyond the
	 * upper band boundary.
	 *
	 * <p>
	 * Non-flipped axis: ceilPx is numerically smaller (higher on screen), so clamp
	 * upward with {@code Math.max}. Flipped axis: ceilPx is numerically larger, so
	 * clamp downward with {@code Math.min}.
	 *
	 * @param ys      screen Y of the data point
	 * @param ceilPx  pixel Y of the upper data boundary
	 * @param flipped {@code true} when the axis is flipped
	 * @return the Y to actually plot
	 */
	private static double clampToCeil(double ys, double ceilPx, double floorPx) {
		return floorPx > ceilPx ? Math.max(ys, ceilPx) // flipped axis: ceilPx is numerically smaller
				: Math.min(ys, ceilPx); // non-flipped: ceilPx is numerically larger
	}

	/**
	 * Linearly interpolates the X coordinate where the series crosses the floor
	 * boundary between {@code lastPoint} and the current point.
	 *
	 * <p>
	 * If {@code lastPoint} is {@code null} or the segment is horizontal at the
	 * boundary, the current or last X is returned without interpolation.
	 *
	 * @param xs        current screen X
	 * @param ys        current screen Y
	 * @param lastPoint previous screen point, or {@code null}
	 * @param floorPx   band floor in pixel space
	 * @return the interpolated crossing X
	 */
	private static double interpolateCrossingX(double xs, double ys, Point2D lastPoint, double floorPx) {

		if (lastPoint == null)
			return xs;

		double dy = lastPoint.getY() - ys;
		if (Math.abs(dy) < CROSSING_EPSILON)
			return lastPoint.getX(); // horizontal -- no crossing to interpolate

		double dx = xs - lastPoint.getX();
		double ratio = (lastPoint.getY() - floorPx) / dy;
		// clamp to [0,1]: ratio outside this range means the crossing is
		// outside the segment, so fall back to the nearer endpoint
		ratio = Math.max(0.0, Math.min(1.0, ratio));
		return lastPoint.getX() + dx * ratio;
	}

	/**
	 * Closes a fill path by dropping to the floor at {@code closeX}, returning
	 * along the floor to {@code startX}, then calling {@link Path2D#closePath()}
	 * to connect back to the {@code moveTo} point.
	 *
	 * @param path    the open path to close
	 * @param closeX  the X at which to descend to the floor
	 * @param floorPx the pixel Y of the band floor
	 * @param startX  the X the path started at, to return to along the floor
	 */
	private static void closePath(Path2D path, double closeX, double floorPx, double startX) {
		path.lineTo(closeX, floorPx); // drop to floor at right edge
		path.lineTo(startX, floorPx); // return along floor to start
		path.closePath(); // close back to moveTo (same point -- no line drawn)
	}

	/**
	 * Constructs a baseline {@link Line2D} along the band floor between the path's
	 * start point and its close X.
	 *
	 * @param start   start point of the fill path (on the floor)
	 * @param endX    X coordinate of the close point
	 * @param floorPx pixel Y of the band floor
	 * @return the baseline segment
	 */
	private static Line2D baseline(Point2D start, double endX, double floorPx) {
		return new Line2D.Double(start.getX(), start.getY(), endX, floorPx);
	}

	// -------------------------------------------------------------------------
	// Private helpers -- rendering
	// -------------------------------------------------------------------------

	/**
	 * Fills all {@link Path2D} regions stored in {@code fillAttributes}. Skips
	 * silently if the path list is {@code null}, empty, or contains {@code null}
	 * entries, or if no fill color is configured.
	 *
	 * @param g2             the graphics context
	 * @param fillAttributes the band whose paths to draw
	 */
	private static void drawFillPaths(Graphics2D g2, FillAttributes fillAttributes) {
		List<Path2D> paths = fillAttributes.getFillPaths();
		if (paths == null || paths.isEmpty())
			return;

		Color fillColor = fillAttributes.getFillPathColor();
		if (fillColor == null)
			return;

		g2.setColor(fillColor);
		for (Path2D path : paths)
			if (path != null)
				g2.fill(path);
	}

	/**
	 * Draws all baseline {@link Line2D} segments stored in {@code fillAttributes}
	 * as dashed lines in {@code baselineColor}. Skips silently if the baseline list
	 * is {@code null} or empty.
	 *
	 * @param g2             the graphics context
	 * @param fillAttributes the band whose baselines to draw
	 * @param baselineColor  the color to use for baseline lines
	 */
	private static void drawBaseLines(Graphics2D g2, FillAttributes fillAttributes, Color baselineColor) {
		List<Line2D> lines = fillAttributes.getFillBaseLines();
		if (lines == null || lines.isEmpty())
			return;

		g2.setStroke(DisplayTools.standardDashedStroke);
		g2.setColor(baselineColor);
		for (Line2D line : lines)
			if (line != null)
				g2.draw(line);
	}
}