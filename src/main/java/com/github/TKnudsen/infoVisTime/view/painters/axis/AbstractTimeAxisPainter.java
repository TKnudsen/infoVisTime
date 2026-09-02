package com.github.TKnudsen.infoVisTime.view.painters.axis;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalPainter;

/**
 * <p>
 * Abstract base class for time axis painters: interprets its {@code long}
 * world values as absolute epoch-millisecond instants and formats tooltips as
 * full calendar date/time rather than the numeric default.
 * </p>
 *
 * @since 2011
 */
public abstract class AbstractTimeAxisPainter extends XAxisNumericalPainter<Long> {

	public AbstractTimeAxisPainter(long startTime, long endTime) {
		super(startTime, endTime);
	}

	public AbstractTimeAxisPainter(Long startTime, Long endTime) {
		super(startTime, endTime);
	}

	public AbstractTimeAxisPainter(Date startTime, Date endTime) {
		super(startTime.getTime(), endTime.getTime());
	}

	public long getStartTime() {
		return super.getMinValue();
	}

	public long getEndTime() {
		return super.getMaxValue();
	}

	/**
	 * Every subclass here interprets its {@code long} values as an absolute
	 * epoch-millisecond instant, whatever the current tick granularity happens to
	 * be -- so unlike the numeric default ("%.2f" on a raw epoch millisecond,
	 * meaningless to a viewer), the tooltip always shows the full, unambiguous
	 * calendar date and time under the cursor.
	 */
	@Override
	protected String formatTooltipValue(Number worldValue) {
		return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(worldValue.longValue()));
	}
}
