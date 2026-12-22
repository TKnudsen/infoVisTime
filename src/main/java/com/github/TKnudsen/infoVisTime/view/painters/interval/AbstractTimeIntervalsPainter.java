package com.github.TKnudsen.infoVisTime.view.painters.interval;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import com.github.TKnudsen.ComplexDataObject.data.interval.NumberInterval;
import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;
import com.github.TKnudsen.infoVis.view.interaction.IRectangleSelection;
import com.github.TKnudsen.infoVis.view.interaction.ISelectionVisualizer;
import com.github.TKnudsen.infoVis.view.interaction.event.NumberIntervalChangeListener;
import com.github.TKnudsen.infoVis.view.interaction.event.NumberIntervalChangedEvent;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalChartPainter;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalPainter;
import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.infoVis.view.visualChannels.position.IPositionEncodingFunction;
import com.github.TKnudsen.infoVisTime.view.painters.axis.TimeAxisTools;

/**
 * <p>
 * Shared base for the {@code interval} package's painters: owns a single X-axis
 * (time domain), and centralizes the state and logic every subclass needs
 * regardless of its own visual encoding -- computing the per-pixel
 * {@link TimeInterval} overlap count ({@link #pixelColorArray}) and its max
 * ({@link #maxOverlayCount}), the inner drawing rectangle, the median start/end
 * marker lines, and the save/restore + median + outline drawing sequence in
 * {@link #drawChart}. A subclass implements only
 * {@link #drawContent(Graphics2D)} (draw its own encoding of
 * {@link #pixelColorArray}) and, if it needs to derive anything further from a
 * freshly computed {@link #pixelColorArray}, {@link #refreshVisualization()}.
 * </p>
 *
 * <p>
 * Named {@code ...Intervals...} (plural), not {@code ...Interval...}, since
 * every subclass paints a whole collection of {@link TimeInterval}s, never a
 * single one.
 * </p>
 *
 * <p>
 * Also wires pan/zoom and rectangle-selection mechanics, shared by every
 * subclass: implements {@link NumberIntervalChangeListener} so a {@code
 * PanningOneAxisHandler}/{@code ZoomingHandler} attached to the enclosing
 * panel can drive the visible time range (which, unlike the axis-owning
 * {@code TimeSeriesChart} family, this class must additionally re-derive
 * {@link #pixelColorArray} against -- see {@link #setXAxisMinValue}), and
 * {@link IRectangleSelection} so a {@code SelectionHandler} can resolve a
 * dragged rectangle to the underlying {@link TimeInterval}s it spans. Neither
 * renders any resulting selection differently yet -- that is left to each
 * subclass's own {@link #drawContent(Graphics2D)}.
 * </p>
 *
 * @version 1.4 revised in September 2026 -- added pan/zoom, rectangle-selection,
 *          and shared selected-overlap highlighting support
 * @since 2013
 */
public abstract class AbstractTimeIntervalsPainter extends XAxisNumericalChartPainter<Long>
		implements NumberIntervalChangeListener, IRectangleSelection<TimeInterval>, ISelectionVisualizer<TimeInterval> {

	protected TimeInterval[] intervals;
	protected long startTime = 0;
	protected long endTime = 1000;

	/** Interval-overlap count per pixel column of {@link #innerRectangle}. */
	protected int[] pixelColorArray;
	/** The largest value in {@link #pixelColorArray}, refreshed alongside it. */
	protected int maxOverlayCount = 0;

	private final int boundaryOffset = 0;
	protected Rectangle2D innerRectangle;

	private float maxAlpha = 1.0f;

	private long medianStart;
	private long medianEnd;
	protected double relativeMedianStart;
	protected double relativeMedianEnd;

	private boolean drawMedians = false;

	private Function<? super TimeInterval, Boolean> selectedFunction;
	private Color selectionColor = new Color(60, 110, 180);

	public AbstractTimeIntervalsPainter(long startTime, long endTime, TimeInterval[] intervals) {
		this.intervals = intervals;
		this.startTime = startTime;
		this.endTime = endTime;

		initializeMedians();
		initializeXAxisPainter(startTime, endTime);
	}

	public AbstractTimeIntervalsPainter(long startTime, long endTime, List<TimeInterval> intervals) {
		this.startTime = startTime;
		this.endTime = endTime;

		convertIntervals(intervals);
		initializeMedians();
		initializeXAxisPainter(startTime, endTime);
	}

	public AbstractTimeIntervalsPainter(TimeInterval[] intervals) {
		this.intervals = intervals;

		setStartEnd();
		initializeMedians();
		initializeXAxisPainter(startTime, endTime);
	}

	public AbstractTimeIntervalsPainter(List<TimeInterval> intervals) {
		convertIntervals(intervals);
		setStartEnd();
		initializeMedians();
		initializeXAxisPainter(startTime, endTime);
	}

	private void setStartEnd() {
		long min = Long.MAX_VALUE;
		long max = Long.MIN_VALUE;

		for (int i = 0; i < intervals.length; i++) {
			min = Math.min(min, intervals[i].getStartTime());
			min = Math.min(min, intervals[i].getEndTime());
			max = Math.max(max, intervals[i].getStartTime());
			max = Math.max(max, intervals[i].getEndTime());
		}

		startTime = min;
		endTime = max;
	}

	private void convertIntervals(List<TimeInterval> intervals) {
		int count = 0;
		for (int i = 0; i < intervals.size(); i++)
			if (intervals.get(i) != null)
				count++;
		this.intervals = new TimeInterval[count];
		count = 0;
		for (int i = 0; i < intervals.size(); i++)
			if (intervals.get(i) != null) {
				this.intervals[count] = intervals.get(i);
				count++;
			}
	}

	private void initializeMedians() {
		setDrawOutline(true);
		setBackgroundPaint(null);

		if (intervals != null && intervals.length > 0) {
			long[] startTimes = new long[intervals.length];
			long[] endTimes = new long[intervals.length];
			for (int i = 0; i < intervals.length; i++) {
				startTimes[i] = intervals[i].getStartTime();
				endTimes[i] = intervals[i].getEndTime();
			}
			Arrays.sort(startTimes);
			Arrays.sort(endTimes);
			medianStart = startTimes[(int) (startTimes.length * 0.5)];
			medianEnd = endTimes[(int) (endTimes.length * 0.5)];
		} else {
			medianStart = -1;
			medianEnd = -1;
		}
	}

	@Override
	public void initializeXAxisPainter(Long min, Long max) {
		this.xAxisPainter = TimeAxisTools.createTimeAxisPainter(startTime, endTime);
	}

	/**
	 * Replaces the x-axis painter outright -- e.g. to switch from the default
	 * {@code ImportantTimeStampsPainter} (see {@code TimeAxisTools}) to {@code
	 * TimeAxisPainterDiagonal}, a plain {@code XAxisNumericalPainter<Long>}, or
	 * {@code DurationAxisPainter} for elapsed-time rather than calendar-time
	 * labels. Re-triggers {@link #setRectangle} afterwards, same as {@link
	 * #setXAxisMinValue}/{@link #setXAxisMaxValue}, so the new painter is
	 * immediately laid out and drawn.
	 */
	public void setXAxisPainter(XAxisNumericalPainter<Long> xAxisPainter) {
		this.xAxisPainter = java.util.Objects.requireNonNull(xAxisPainter, "xAxisPainter");
		startTime = xAxisPainter.getMinValue();
		endTime = xAxisPainter.getMaxValue();
		setRectangle(getRectangle());
	}

	/**
	 * The x-axis's position-encoding function -- what a {@code
	 * PanningOneAxisHandler}/{@code ZoomingHandler} needs to drive this
	 * painter's visible time range.
	 */
	public IPositionEncodingFunction getXPositionEncodingFunction() {
		return xAxisPainter.getPositionEncodingFunction();
	}

	/**
	 * Keeps {@link #startTime} (used by {@link #setRectangle}'s own overlap-count
	 * math, independent of the axis painter's own bounds) in sync before
	 * delegating -- the inherited implementation already re-triggers {@link
	 * #setRectangle} once it returns, so by then {@link #pixelColorArray} is
	 * rebuilt against the new range too.
	 */
	@Override
	public void setXAxisMinValue(Long xAxisMinValue) {
		this.startTime = xAxisMinValue;
		super.setXAxisMinValue(xAxisMinValue);
	}

	/** See {@link #setXAxisMinValue}. */
	@Override
	public void setXAxisMaxValue(Long xAxisMaxValue) {
		this.endTime = xAxisMaxValue;
		super.setXAxisMaxValue(xAxisMaxValue);
	}

	@Override
	public void numberIntervalChanged(NumberIntervalChangedEvent event) {
		NumberInterval newTimeInterval = event.getNewNumberInterval();

		setXAxisMinValue(newTimeInterval.getStart().longValue());
		setXAxisMaxValue(newTimeInterval.getEnd().longValue());
	}

	/**
	 * Resolves a dragged screen rectangle to the {@link TimeInterval}s it spans
	 * -- there is no per-interval mark to hit-test against (every subclass draws
	 * an aggregate, per-pixel encoding of {@link #pixelColorArray}), so this maps
	 * the rectangle's x-range back to world time via the axis and returns every
	 * interval overlapping that window, regardless of the rectangle's y-range.
	 */
	@Override
	public List<TimeInterval> getElementsInRectangle(RectangularShape rectangle) {
		List<TimeInterval> elements = new ArrayList<>();

		if (rectangle == null || intervals == null)
			return elements;

		IPositionEncodingFunction xPositionEncodingFunction = getXPositionEncodingFunction();
		long worldMin = xPositionEncodingFunction.inverseMapping(rectangle.getMinX()).longValue();
		long worldMax = xPositionEncodingFunction.inverseMapping(rectangle.getMaxX()).longValue();

		for (TimeInterval interval : intervals)
			if (interval.getStartTime() <= worldMax && interval.getEndTime() >= worldMin)
				elements.add(interval);

		return elements;
	}

	@Override
	public final void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (getChartRectangle() == null || Double.isNaN(getChartRectangle().getX()) || Double.isNaN(getChartRectangle().getY())
				|| Double.isNaN(getChartRectangle().getWidth()) || Double.isNaN(getChartRectangle().getHeight())
				|| getChartRectangle().getWidth() <= 0 || getChartRectangle().getHeight() <= 0) {
			pixelColorArray = null;
			return;
		}

		innerRectangle = new Rectangle2D.Double(getChartRectangle().getX() + boundaryOffset,
				getChartRectangle().getY() + boundaryOffset, getChartRectangle().getWidth() - 2 * boundaryOffset,
				getChartRectangle().getHeight() - 2 * boundaryOffset);

		if (medianStart == -1)
			relativeMedianStart = Double.NaN;
		else
			relativeMedianStart = (medianStart - startTime) / (double) (endTime - startTime);
		if (medianEnd == -1)
			relativeMedianEnd = Double.NaN;
		else
			relativeMedianEnd = (medianEnd - startTime) / (double) (endTime - startTime);

		pixelColorArray = new int[(int) Math.abs(getChartRectangle().getMaxX())];
		for (int i = 0; i < intervals.length; i++) {
			int[] pixelRange = computePixelRange(intervals[i]);

			for (int j = pixelRange[0]; j < pixelRange[1]; j++) {
				// intervals that extend past the chart's visible edge (e.g. while panning
				// or zoomed in) are expected, not an error -- clamp by skipping silently
				if (j < 0 || j > pixelColorArray.length - 1)
					continue;
				pixelColorArray[j]++;
			}
		}

		maxOverlayCount = 0;
		for (int count : pixelColorArray)
			maxOverlayCount = Math.max(maxOverlayCount, count);

		if (innerRectangle.getHeight() < 10 || innerRectangle.getWidth() < 300)
			setDrawOutline(false);

		refreshVisualization();
	}

	/**
	 * {@code [pixelStart, pixelEnd)}, clamped to {@link #pixelColorArray}'s
	 * bounds -- the same start/end pixel-column math {@link #setRectangle} uses
	 * to build {@link #pixelColorArray}, factored out so {@link
	 * #computePixelHasSelectedOverlap()} stays consistent with it by
	 * construction rather than by duplicated arithmetic.
	 */
	private int[] computePixelRange(TimeInterval interval) {
		int xStart = (int) (innerRectangle.getMinX()
				+ ((interval.getStartTime() - startTime) / (double) (endTime - startTime)) * innerRectangle.getWidth());
		int xEnd = (int) (innerRectangle.getMinX()
				+ ((interval.getEndTime() - startTime) / (double) (endTime - startTime)) * innerRectangle.getWidth());

		// Upper bound clamps to length (not length - 1): the returned range is
		// half-open per this method's own contract above, so every consumer's
		// loop is "j < pixelRange[1]" -- clamping to length - 1 made the
		// rightmost pixel column (index length - 1) unreachable for any
		// interval extending to or past the visible window's right edge,
		// silently undercounting that column's overlap/selection state.
		return new int[] { Math.max(0, xStart), Math.min(pixelColorArray.length, xEnd) };
	}

	/**
	 * Recomputes whatever this painter's own encoding needs to derive from a
	 * freshly refreshed {@link #pixelColorArray}/{@link #innerRectangle} -- called
	 * at the end of {@link #setRectangle}. A no-op unless overridden (some
	 * subclasses need nothing beyond what the base class already computed).
	 */
	protected void refreshVisualization() {
	}

	@Override
	public final void drawChart(Graphics2D g2) {
		if (pixelColorArray == null)
			return;

		Color c = g2.getColor();
		g2.setStroke(DisplayTools.standardStroke);

		drawContent(g2);

		if (isDrawMedians()) {
			g2.setColor(fontColor);
			drawMedianLines(g2);
		}

		// Outline is drawn in a fixed color; mainly useful for debugging layout.
		if (isDrawOutline())
			DisplayTools.drawRectangle(g2, innerRectangle, Color.GREEN);

		g2.setColor(c);
	}

	/** Draws this painter's own visual encoding of {@link #pixelColorArray}. */
	protected abstract void drawContent(Graphics2D g2);

	@Override
	public void setSelectedFunction(Function<? super TimeInterval, Boolean> selectedFunction) {
		this.selectedFunction = selectedFunction;
	}

	protected final boolean isSelected(TimeInterval interval) {
		return selectedFunction != null && Boolean.TRUE.equals(selectedFunction.apply(interval));
	}

	/**
	 * Recomputed fresh on every call (unlike {@link #pixelColorArray}, which is
	 * only rebuilt on {@link #setRectangle}) so it always reflects whatever
	 * {@link #setSelectedFunction} currently returns -- {@code true} at index
	 * {@code i} means at least one selected {@link TimeInterval} covers pixel
	 * column {@code i}. All-{@code false} if no selection function is set.
	 */
	protected boolean[] computePixelHasSelectedOverlap() {
		boolean[] hasSelectedOverlap = new boolean[pixelColorArray.length];

		if (selectedFunction == null)
			return hasSelectedOverlap;

		for (TimeInterval interval : intervals) {
			if (!isSelected(interval))
				continue;

			int[] pixelRange = computePixelRange(interval);
			for (int j = pixelRange[0]; j < pixelRange[1]; j++)
				if (j >= 0 && j < hasSelectedOverlap.length)
					hasSelectedOverlap[j] = true;
		}

		return hasSelectedOverlap;
	}

	public Color getSelectionColor() {
		return selectionColor;
	}

	public void setSelectionColor(Color selectionColor) {
		this.selectionColor = selectionColor;
	}

	private void drawMedianLines(Graphics2D g2) {
		if (!Double.isNaN(relativeMedianStart))
			DisplayTools.drawLine(g2, innerRectangle.getMinX() + innerRectangle.getWidth() * relativeMedianStart,
					innerRectangle.getMinY() + innerRectangle.getHeight() * 0.2,
					innerRectangle.getMinX() + innerRectangle.getWidth() * relativeMedianStart,
					innerRectangle.getMinY() + innerRectangle.getHeight() * 0.8);
		if (!Double.isNaN(relativeMedianEnd))
			DisplayTools.drawLine(g2, innerRectangle.getMinX() + innerRectangle.getWidth() * relativeMedianEnd,
					innerRectangle.getMinY() + innerRectangle.getHeight() * 0.2,
					innerRectangle.getMinX() + innerRectangle.getWidth() * relativeMedianEnd,
					innerRectangle.getMinY() + innerRectangle.getHeight() * 0.8);
		if (!Double.isNaN(relativeMedianStart) && !Double.isNaN(relativeMedianEnd))
			DisplayTools.drawLine(g2, innerRectangle.getMinX() + innerRectangle.getWidth() * relativeMedianStart,
					innerRectangle.getMinY() + innerRectangle.getHeight() * 0.5,
					innerRectangle.getMinX() + innerRectangle.getWidth() * relativeMedianEnd,
					innerRectangle.getMinY() + innerRectangle.getHeight() * 0.5);
	}

	public float getMaxAlpha() {
		return maxAlpha;
	}

	public void setMaxAlpha(float maxAlpha) {
		if (maxAlpha > 0.0f && maxAlpha <= 1.0f)
			this.maxAlpha = maxAlpha;
	}

	public boolean isDrawMedians() {
		return drawMedians;
	}

	public void setDrawMedians(boolean drawMedians) {
		this.drawMedians = drawMedians;
	}
}
