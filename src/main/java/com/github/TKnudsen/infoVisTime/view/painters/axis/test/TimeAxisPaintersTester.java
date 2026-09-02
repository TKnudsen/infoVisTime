package com.github.TKnudsen.infoVisTime.view.painters.axis.test;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;

import com.github.TKnudsen.infoVisTime.view.painters.axis.DurationAxisPainter;
import com.github.TKnudsen.infoVisTime.view.painters.axis.TimeAxisPainterDiagonal;
import com.github.TKnudsen.infoVisTime.view.painters.axis.TimeAxisTools;
import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalPainter;
import com.github.TKnudsen.infoVis.view.panels.InfoVisChartPanel;
import com.github.TKnudsen.infoVis.view.ui.NimbusUITools;

/**
 * <p>
 * Visual, side-by-side comparison of every axis painter in
 * {@code com.github.TKnudsen.infoVisTime.view.painters.axis} (plus the raw
 * infoVis {@link XAxisNumericalPainter} baseline they all build on), stacked
 * one row per painter so tick placement and label formatting can be compared
 * at exactly the same temporal span. A slider varies that span from 10
 * milliseconds to 10 years -- the full range these painters are expected to
 * handle -- to see where a painter's quantization degrades or breaks down.
 * </p>
 *
 * <p>
 * Every row above is an {@link java.time.Instant}-flavored painter -- it
 * formats its {@code long} value as an absolute calendar timestamp, anchored to
 * a fixed reference "now". The last row, {@link DurationAxisPainter}, is the
 * {@link java.time.Duration} counterpart: it is fed a RELATIVE range ({@code 0}
 * to the span itself) rather than the reference-anchored range every other row
 * gets, since its labels ("0 ms, 5 ms, 10 ms") only make sense relative to an
 * elapsed-time origin, not a calendar instant.
 * </p>
 *
 * <p>
 * Not a unit test -- a manual comparison tool, run via {@link #main}.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class TimeAxisPaintersTester {

	private static final long[] SPAN_MILLIS = { 10L, 100L, 1_000L, 10_000L, 60_000L, 600_000L, 3_600_000L, 21_600_000L,
			86_400_000L, 604_800_000L, 2_592_000_000L, 7_776_000_000L, 15_552_000_000L, 31_536_000_000L,
			63_072_000_000L, 157_680_000_000L, 315_360_000_000L };

	private static final String[] SPAN_LABELS = { "10 ms", "100 ms", "1 sec", "10 sec", "1 min", "10 min", "1 hour",
			"6 hours", "1 day", "1 week", "1 month", "3 months", "6 months", "1 year", "2 years", "5 years",
			"10 years" };

	private static final long referenceEndTime = System.currentTimeMillis();

	public static void main(String[] args) {

		NimbusUITools.switchToNimbus();

		JFrame frame = new JFrame("Time Axis Painters -- Side by Side");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLayout(new BorderLayout());

		List<Row> rows = new ArrayList<>();
		rows.add(new Row("XAxisNumericalPainter<Long> (raw baseline, no date formatting)", false,
				(start, end) -> new XAxisNumericalPainter<Long>(start, end)));
		rows.add(new Row("TimeAxisPainterDiagonal (old-hierarchy default)", false, TimeAxisPainterDiagonal::new));
		// via TimeAxisTools, mirroring real usage: paired with an auto-picked
		// TimeQuantization rather than the bare constructor's YEARS default, which
		// renders nothing at sub-year spans
		rows.add(new Row("ImportantTimeStampsPainter (Instant -- the actively used one)", false,
				TimeAxisTools::createTimeAxisPainter));
		rows.add(new Row("DurationAxisPainter (Duration -- new, relative elapsed time)", true,
				DurationAxisPainter::new));

		JPanel rowsPanel = new JPanel();
		rowsPanel.setLayout(new BoxLayout(rowsPanel, BoxLayout.Y_AXIS));
		for (Row row : rows)
			rowsPanel.add(row.panel);

		JLabel spanLabel = new JLabel(SPAN_LABELS[SPAN_LABELS.length - 1], SwingConstants.CENTER);
		spanLabel.setFont(spanLabel.getFont().deriveFont(Font.BOLD, 14f));

		JSlider slider = new JSlider(0, SPAN_MILLIS.length - 1, SPAN_MILLIS.length - 1);
		slider.setMajorTickSpacing(1);
		slider.setSnapToTicks(true);
		slider.addChangeListener(e -> applySpan(slider.getValue(), spanLabel, rows));

		JPanel controlPanel = new JPanel(new BorderLayout());
		controlPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
		controlPanel.add(spanLabel, BorderLayout.NORTH);
		controlPanel.add(slider, BorderLayout.CENTER);

		frame.add(controlPanel, BorderLayout.NORTH);
		frame.add(rowsPanel, BorderLayout.CENTER);

		applySpan(SPAN_MILLIS.length - 1, spanLabel, rows);

		frame.setSize(1050, 60 * rows.size() + 110);
		frame.setLocation(50, 50);
		frame.setVisible(true);
	}

	private static void applySpan(int index, JLabel spanLabel, List<Row> rows) {
		spanLabel.setText(SPAN_LABELS[index]);

		long span = SPAN_MILLIS[index];
		long instantStart = referenceEndTime - span;
		for (Row row : rows)
			row.update(instantStart, referenceEndTime, span);
	}

	/**
	 * One labeled row: a fixed-height {@link InfoVisChartPanel} hosting a single
	 * axis painter, rebuilt from scratch (via {@code factory}) on every span change
	 * rather than mutated in place, mirroring how these painters are normally
	 * constructed with a fixed start/end time.
	 *
	 * <p>
	 * {@code relative} selects which range the factory is fed: an Instant-style row
	 * gets the reference-anchored {@code (instantStart, instantEnd)} pair, a
	 * Duration-style row gets {@code (0, span)} instead -- its labels only make
	 * sense relative to an elapsed-time origin.
	 */
	private static final class Row {
		private final boolean relative;
		private final BiFunction<Long, Long, ChartPainter> factory;
		private final InfoVisChartPanel chartPanel = new InfoVisChartPanel();
		final JPanel panel;

		Row(String name, boolean relative, BiFunction<Long, Long, ChartPainter> factory) {
			this.relative = relative;
			this.factory = factory;

			JLabel label = new JLabel(name);
			label.setPreferredSize(new Dimension(340, 50));

			chartPanel.setPreferredSize(new Dimension(600, 50));

			panel = new JPanel(new BorderLayout());
			panel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
			panel.add(label, BorderLayout.WEST);
			panel.add(chartPanel, BorderLayout.CENTER);
			panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
		}

		void update(long instantStart, long instantEnd, long span) {
			chartPanel.removeChartPainters();
			chartPanel.addChartPainter(relative ? factory.apply(0L, span) : factory.apply(instantStart, instantEnd));
			chartPanel.repaint();
		}
	}
}
