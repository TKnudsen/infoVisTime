package com.github.TKnudsen.infoVisTime.view.painters.color;

import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.infoVis.view.visualChannels.position.IPositionEncodingFunction;
import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunction;
import com.github.TKnudsen.infoVis.view.visualChannels.position.x.IXPositionEncoding;

/**
 * <p>
 * Draws one vertical, full-height colored line per timestamp -- e.g. for
 * showing discrete events, states, or categories distributed over time as a
 * colored strip. Not a chart of numeric values: there is no Y-axis meaning,
 * only the X position (time) and the paint at that position. Uses the enclosing
 * chart's X encoding when supplied, or its own [minTime, maxTime] mapping when
 * used independently.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class TimeSeriesColorOverTimePainter extends ChartPainter implements IXPositionEncoding {

	private final List<Long> timeStamps;

	private final Function<? super Long, ? extends Paint> colorMapping;

	private IPositionEncodingFunction xPositionEncodingFunction;
	private boolean externalXEncoding;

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

		if (rectangle == null || externalXEncoding)
			return;

		xPositionEncodingFunction.setMinPixel(rectangle.getMinX());
		xPositionEncodingFunction.setMaxPixel(rectangle.getMaxX());
	}

	@Override
	public void setXPositionEncodingFunction(IPositionEncodingFunction function) {
		xPositionEncodingFunction = Objects.requireNonNull(function, "function");
		externalXEncoding = true;
	}

	@Override
	public void draw(Graphics2D g2) {
		if (getRectangle() == null)
			return;

		Graphics2D graphics = (Graphics2D) g2.create();
		try {
			graphics.clip(getRectangle());

			double minY = getRectangle().getMinY();
			double maxY = getRectangle().getMaxY();

			for (Long timeStamp : timeStamps) {
				double xPos = xPositionEncodingFunction.apply(timeStamp);
				Paint color = colorMapping.apply(timeStamp);

				graphics.setPaint(color);
				DisplayTools.drawLine(graphics, xPos, minY, xPos, maxY);
			}

		} finally {
			graphics.dispose();
		}
	}

}
