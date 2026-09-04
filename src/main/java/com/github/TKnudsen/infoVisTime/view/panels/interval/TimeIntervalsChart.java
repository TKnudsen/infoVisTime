package com.github.TKnudsen.infoVisTime.view.panels.interval;

import com.github.TKnudsen.infoVis.view.panels.InfoVisChartPanel;
import com.github.TKnudsen.infoVisTime.view.painters.interval.AbstractTimeIntervalsPainter;

/**
 * <p>
 * A thin, generic {@link InfoVisChartPanel} wrapping any single {@link
 * AbstractTimeIntervalsPainter} -- {@code TimeIntervalsHistogramPainter},
 * {@code TimeIntervalsBoxPlotPainter}, {@code
 * TimeIntervalsOpacityBendsPainter}, or any future sibling.
 * </p>
 *
 * <p>
 * Unlike the {@code TimeSeriesPainter}/{@code TimeSeriesChart} split
 * elsewhere in this package, every {@link AbstractTimeIntervalsPainter}
 * already owns its own X-axis directly (it extends {@code
 * XAxisNumericalChartPainter<Long>}), so there is no axis-ownership or
 * multi-painter-composition work for a chart class to do here -- this class
 * exists purely so a consuming application has a named, typed panel to hold
 * onto (with {@link #getPainter()}) instead of reaching for {@code
 * InfoVisChartPanel} and {@code addChartPainter(...)} itself every time.
 * </p>
 *
 * <p>
 * No pan/zoom wiring is attached here -- these painters' own axis has no
 * {@code NumberIntervalChangeListener} story of its own yet. Attach {@link
 * com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler}/
 * {@link com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler}
 * to the wrapped painter directly if that's ever needed.
 * </p>
 *
 * @param <T> the wrapped painter's concrete type
 * @version 1.0
 * @since 2026
 */
public class TimeIntervalsChart<T extends AbstractTimeIntervalsPainter> extends InfoVisChartPanel {

	private static final long serialVersionUID = 1L;

	private final T painter;

	public TimeIntervalsChart(T painter) {
		super();

		this.painter = painter;

		addChartPainter(painter);
	}

	public T getPainter() {
		return painter;
	}
}
