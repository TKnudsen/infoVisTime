package com.github.TKnudsen.infoVisTime.view.painters.interval;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;
import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;

public class TimeIntervalsPaintersTester {
	private static int start = 0;
	private static int end = 1_000_000_000;
	private static List<TimeInterval> intervals;

	public static void main(String[] args) {
		int numIntervals = 100;
		intervals = new ArrayList<>();

		Random rnd = new Random();
		for (int i = 0; i < numIntervals; i++) {
			long startTime = (long) (Math.max(start, rnd.nextInt(end) - 0.3 * end));
			long endTime = rnd.nextInt(end);

			if (startTime < endTime)
				intervals.add(new TimeInterval(startTime, endTime));
			else
				intervals.add(new TimeInterval(endTime, startTime));
		}

		testTimeIntervalsOpacityBendsPainter();
		testTimeIntervalsBoxPlotPainter();
		testTimeIntervalsHistogramPainter();
	}

	public static void testTimeIntervalsOpacityBendsPainter() {
		TimeIntervalsOpacityBendsPainter p1 = new TimeIntervalsOpacityBendsPainter(intervals);
		SVGFrameTools.dropSVGFrame(p1, "TimeIntervalsOpacityBendsPainter", 800, 300);
	}

	public static void testTimeIntervalsBoxPlotPainter() {
		TimeIntervalsBoxPlotPainter p1 = new TimeIntervalsBoxPlotPainter(intervals);
		SVGFrameTools.dropSVGFrame(p1, "TimeIntervalsBoxPlotPainter", 800, 300);
	}

	public static void testTimeIntervalsHistogramPainter() {
		TimeIntervalsHistogramPainter p1 = new TimeIntervalsHistogramPainter(intervals);
		SVGFrameTools.dropSVGFrame(p1, "TimeIntervalsHistogramPainter", 800, 300);
	}

}
