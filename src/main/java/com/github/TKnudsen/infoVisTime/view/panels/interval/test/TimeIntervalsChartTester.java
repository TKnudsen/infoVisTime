package com.github.TKnudsen.infoVisTime.view.panels.interval.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;
import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVisTime.view.painters.interval.TimeIntervalsBoxPlotPainter;
import com.github.TKnudsen.infoVisTime.view.painters.interval.TimeIntervalsGanttPainter;
import com.github.TKnudsen.infoVisTime.view.painters.interval.TimeIntervalsHistogramPainter;
import com.github.TKnudsen.infoVisTime.view.painters.interval.TimeIntervalsOpacityBendsPainter;
import com.github.TKnudsen.infoVisTime.view.panels.interval.TimeIntervalsChart;
import com.github.TKnudsen.infoVisTime.view.panels.interval.TimeIntervalsCharts;

import de.javagl.selection.SelectionEvent;
import de.javagl.selection.SelectionListener;
import de.javagl.selection.SelectionModel;

/**
 * Manual demo for {@link TimeIntervalsChart}, wrapping all four interval
 * painters and wiring interactivity via {@link TimeIntervalsCharts} --
 * right-drag to pan, scroll to zoom, left-drag to select. Only
 * {@link TimeIntervalsGanttPainter} renders the selection itself (each
 * selected row turns blue); the other three only show the transient dashed
 * selection rectangle, since they have no per-interval mark to highlight.
 *
 * @since 2026
 */
public class TimeIntervalsChartTester {

	public static void main(String[] args) {
		int numIntervals = 100;
		int start = 0;
		int end = 1_000_000_000;

		List<TimeInterval> intervals = new ArrayList<>();
		Random rnd = new Random();
		for (int i = 0; i < numIntervals; i++) {
			long startTime = (long) (Math.max(start, rnd.nextInt(end) - 0.3 * end));
			long endTime = rnd.nextInt(end);

			if (startTime < endTime)
				intervals.add(new TimeInterval(startTime, endTime));
			else
				intervals.add(new TimeInterval(endTime, startTime));
		}

		long xMin = intervals.stream().mapToLong(TimeInterval::getStartTime).min().orElse(0);
		long xMax = intervals.stream().mapToLong(TimeInterval::getEndTime).max().orElse(1);

		dropInteractiveChart(new TimeIntervalsChart<>(new TimeIntervalsOpacityBendsPainter(intervals)),
				"TimeIntervalsChart<OpacityBends>", xMin, xMax);
		dropInteractiveChart(new TimeIntervalsChart<>(new TimeIntervalsBoxPlotPainter(intervals)),
				"TimeIntervalsChart<BoxPlot>", xMin, xMax);
		dropInteractiveChart(new TimeIntervalsChart<>(new TimeIntervalsHistogramPainter(intervals)),
				"TimeIntervalsChart<Histogram>", xMin, xMax);
		dropInteractiveChart(new TimeIntervalsChart<>(new TimeIntervalsGanttPainter(intervals)),
				"TimeIntervalsChart<Gantt>", xMin, xMax);
	}

	private static void dropInteractiveChart(TimeIntervalsChart<?> chart, String title, long xMin, long xMax) {
		SVGFrameTools.dropSVGFrame(chart, title, 800, 300);

		TimeIntervalsCharts.addPanning(chart, xMin, xMax);
		TimeIntervalsCharts.addZooming(chart, xMin, xMax);

		SelectionModel<TimeInterval> selectionModel = TimeIntervalsCharts.addSelection(chart);
		selectionModel.addSelectionListener(new SelectionListener<TimeInterval>() {
			@Override
			public void selectionChanged(SelectionEvent<TimeInterval> selectionEvent) {
				System.out.println(title + " -- selected intervals:");
				for (TimeInterval interval : selectionModel.getSelection())
					System.out.println("  " + interval);
			}
		});
	}
}
