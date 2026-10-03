package com.github.TKnudsen.infoVisTime.view.painters.color;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunction;

/**
 * Draws one vertical, full-height colored line per timestamp -- e.g. for
 * showing discrete events, states, or categories distributed over time as a
 * colored strip. Not a chart of numeric values: there is no Y-axis meaning,
 * only the X position (time) and the paint at that position. Positions
 * itself via its own [minTime, maxTime] -> pixel mapping rather than owning
 * an axis painter, so the enclosing chart's own X-axis (drawn separately)
 * stays the only axis rendered -- an earlier version drew a second, competing
 * axis of its own.
 *
 * @since 2026
 */
public class TimeSeriesColorOverTimePainter extends ChartPainter {

	private final List<Long> timeStamps;

	private final Function<? super Long, ? extends Paint> colorMapping;

	private final PositionEncodingFunction xPositionEncodingFunction;

	private final long minTime;
	private final long maxTime;

	public TimeSeriesColorOverTimePainter(List<Long> timeStamps,
			Function<? super Long, ? extends Paint> colorMapping) {
		this(timeStamps, minOf(timeStamps), maxOf(timeStamps), colorMapping);
	}

	public TimeSeriesColorOverTimePainter(List<Long> timeStamps, Long minTime, Long maxTime,
			Function<? super Long, ? extends Paint> colorMapping) {
		Objects.requireNonNull(timeStamps, "TimeSeriesColorOverTimePainter: timeStamps must not be null");
		if (timeStamps.isEmpty())
			throw new IllegalArgumentException("TimeSeriesColorOverTimePainter: timeStamps must not be empty");
		Objects.requireNonNull(colorMapping, "TimeSeriesColorOverTimePainter: colorMapping must not be null");

		this.timeStamps = timeStamps;
		this.colorMapping = colorMapping;
		this.minTime = minTime;
		this.maxTime = maxTime;
		this.xPositionEncodingFunction = new PositionEncodingFunction(minTime, maxTime, 0d, 1d);
	}

	public long getMinTime() {
		return minTime;
	}

	public long getMaxTime() {
		return maxTime;
	}

	private static long minOf(List<Long> timeStamps) {
		requireNonEmpty(timeStamps);

		long min = Long.MAX_VALUE;
		for (Long timeStamp : timeStamps)
			min = Math.min(min, timeStamp);
		return min;
	}

	private static long maxOf(List<Long> timeStamps) {
		requireNonEmpty(timeStamps);

		long max = Long.MIN_VALUE;
		for (Long timeStamp : timeStamps)
			max = Math.max(max, timeStamp);
		return max;
	}

	private static void requireNonEmpty(List<Long> timeStamps) {
		Objects.requireNonNull(timeStamps, "TimeSeriesColorOverTimePainter: timeStamps must not be null");
		if (timeStamps.isEmpty())
			throw new IllegalArgumentException("TimeSeriesColorOverTimePainter: timeStamps must not be empty");
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (rectangle == null)
			return;

		xPositionEncodingFunction.setMinPixel(rectangle.getMinX());
		xPositionEncodingFunction.setMaxPixel(rectangle.getMaxX());
	}

	@Override
	public void draw(Graphics2D g2) {
		if (getRectangle() == null)
			return;

		Color originalColor = g2.getColor();

		double minY = getRectangle().getMinY();
		double maxY = getRectangle().getMaxY();

		for (Long timeStamp : timeStamps) {
			double xPos = xPositionEncodingFunction.apply(timeStamp);
			Paint color = colorMapping.apply(timeStamp);

			g2.setPaint(color);
			DisplayTools.drawLine(g2, xPos, minY, xPos, maxY);
		}

		g2.setColor(originalColor);
	}

}
