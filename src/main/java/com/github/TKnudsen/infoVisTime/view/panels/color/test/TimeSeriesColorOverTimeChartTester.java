package com.github.TKnudsen.infoVisTime.view.panels.color.test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeDuration;
import com.github.TKnudsen.ComplexDataObject.data.time.TimeQuantization;
import com.github.TKnudsen.ComplexDataObject.model.tools.DateTools;
import com.github.TKnudsen.infoVis.view.frames.SVGFrameTools;
import com.github.TKnudsen.infoVisTime.view.panels.color.TimeSeriesColorOverTimeChart;

/**
 * Manual demo for {@link TimeSeriesColorOverTimeChart}.
 *
 * @since 2026
 */
public class TimeSeriesColorOverTimeChartTester {

	public static void main(String[] args) {
		long startTime = DateTools.createDate(2020, 1, 1, 0, 0, 0, 0).getTime();
		long endTime = DateTools.createDate(2020, 3, 1, 0, 0, 0, 0).getTime();
		TimeDuration step = new TimeDuration(TimeQuantization.HOURS, 6);

		Random random = new Random(42);
		List<Color> palette = List.of(Color.BLUE, Color.RED, Color.GREEN.darker(), Color.ORANGE);

		List<Long> timeStamps = new ArrayList<>();
		for (long t = startTime; t <= endTime; t += step.getDuration())
			timeStamps.add(t);

		TimeSeriesColorOverTimeChart chart = new TimeSeriesColorOverTimeChart(timeStamps,
				timeStamp -> palette.get(random.nextInt(palette.size())));

		SVGFrameTools.dropSVGFrame(chart, "TimeSeriesColorOverTimeChart Tester", 1000, 150);
	}
}
