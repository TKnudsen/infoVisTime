package com.github.TKnudsen.infoVisTime.view.painters.axis;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeQuantization;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalPainter;
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

/**
 * Factory helpers for constructing a time-appropriate x-axis painter, either
 * for an explicit {@link TimeAxisPainterType} or a default choice derived
 * from the interval's own width.
 *
 * @since 2026
 */
public class TimeAxisTools {

	public static XAxisNumericalPainter<Long> initializeXAxisPainter(Long min, Long max,
			TimeAxisPainterType timeAxisPainterType) {

		XAxisNumericalPainter<Long> xAxisPainter;

		switch (timeAxisPainterType) {
		case TimeAxisPainterDiagonal:
			xAxisPainter = new TimeAxisPainterDiagonal(min, max);
			break;
		case TimeStampCounterPainter:
			xAxisPainter = new XAxisNumericalPainter<Long>(min, max);
			break;
		case ImportantTimeStampsPainter:
			xAxisPainter = new ImportantTimeStampsPainter(min, max);
			break;
		default:
			xAxisPainter = new TimeAxisPainterDiagonal(min, max);
			break;
		}
		xAxisPainter.setBackgroundPaint(null);
		xAxisPainter.setMarkerDistanceInPixels(66);

		return xAxisPainter;
	}

	/**
	 * creates a default xAxis Painter for a given time interval.
	 * 
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	public static XAxisNumericalPainter<Long> createTimeAxisPainter(Long startTime, Long endTime) {

		TimeQuantization timeQuantization = TimeSeriesTools
				.calculateSuitableTimeQuantization(Math.abs(endTime - startTime));

		ImportantTimeStampsPainter importantTimeStampsPainter = new ImportantTimeStampsPainter(startTime, endTime,
				timeQuantization);

		// Left as single-row (the painter's own default) -- its calculateMarkerPositions()
		// now avoids overlap on its own, and most embeddings don't have vertical room
		// to spare for a second label row anyway.

		return importantTimeStampsPainter;
	}
}
