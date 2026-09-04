package com.github.TKnudsen.infoVisTime.view.panels;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Paint;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.github.TKnudsen.infoVisTime.view.painters.axis.ImportantTimeStampsPainter;
import com.github.TKnudsen.ComplexDataObject.data.interval.NumberInterval;
import com.github.TKnudsen.infoVis.view.interaction.event.NumberIntervalChangeListener;
import com.github.TKnudsen.infoVis.view.interaction.event.NumberIntervalChangedEvent;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.YAxisNumericalPainter;
import com.github.TKnudsen.infoVis.view.painters.string.TitlePainter;
import com.github.TKnudsen.infoVis.view.panels.axis.XYNumericalChartPanel;

/**
 * <p>
 * Shared base for every time-series chart panel: owns the X/Y axes (a
 * {@code Long} timestamp domain, a {@code Double} value domain), the
 * pan/zoom interval-sync wiring, and time-appropriate axis-painter defaults.
 * Builds nothing on its own -- a subclass constructs whatever painter(s) it
 * needs (a single series, a bundle, a bundle plus per-series colors, or
 * anything else), computes its own axis bounds however makes sense for that
 * painter, and wires both together itself, typically like this:
 * </p>
 *
 * <pre>
 * public MyChart(...) {
 *     super();
 *
 *     MyPainter painter = new MyPainter(...); // whatever this chart needs
 *
 *     initializeXAxisPainter(..., ...); // this chart's own bounds
 *     initializeYAxisPainter(..., ...);
 *
 *     addChartPainter(painter, true, true);
 * }
 * </pre>
 *
 * <p>
 * An earlier version of this class instead took a single
 * {@code T extends ITimeSeries<?>} constructor argument and drove axis
 * initialization and painter construction through abstract hooks invoked
 * from its own constructor -- but that ties every subclass's construction
 * data to one value derivable from a single time series, which breaks down
 * the moment a painter legitimately needs a second, non-time-series
 * construction argument (e.g. {@code StackedAreaChartPainter}'s per-series
 * {@code List<Color>}). Subclasses now do this work themselves, in their own
 * constructor, after their own fields already exist -- no virtual dispatch
 * during {@code super()} construction, no data shape assumed.
 * </p>
 *
 * <p>
 * Deliberately makes no selection assumption: {@code IRectangleSelection}/
 * {@code IShapeSelection}/{@code IClickSelection}/{@code ISelectionVisualizer}
 * are NOT declared here, since not every time-series chart has (or should
 * have) a selection story of its own -- {@link
 * com.github.TKnudsen.infoVisTime.view.panels.bundle.TimeSeriesBundleChart}
 * is a real example: its base (no-selection) variant has none, and only its
 * {@code WithPointSelection}/{@code WithSeriesSelection} subclasses add them,
 * each wired to what it actually manages. A subclass that wants selection
 * declares and implements those interfaces itself (see
 * {@code TimeSeriesUnivariateChart}).
 * </p>
 *
 * @since 2026
 */
public abstract class TimeSeriesChart extends XYNumericalChartPanel<Long, Double>
		implements NumberIntervalChangeListener {

	/**
	 *
	 */
	private static final long serialVersionUID = -7273395732755262504L;

	private final List<NumberIntervalChangeListener> timeIntervalListeners = new CopyOnWriteArrayList<>();

	private TitlePainter titlePainter;

	protected TimeSeriesChart() {
		setBackground(null);
	}

	@Override
	public void initializeXAxisPainter(Long min, Long max) {
		setXAxisPainter(new ImportantTimeStampsPainter(min, max));
	}

	@Override
	public void initializeYAxisPainter(Double min, Double max) {
		setYAxisPainter(new YAxisNumericalPainter<Double>(min, max));
	}

	public abstract void setPaint(Paint paint);

	public abstract void setStroke(BasicStroke stroke);

	/**
	 * Recolors both axis painters (line and label font alike) -- e.g. for a dark
	 * theme, where the axis default (black) is illegible against a dark
	 * background.
	 */
	public void setAxisPaintersColor(Color color) {
		xAxisPainter.setPaint(color);
		xAxisPainter.setFontColor(color);
		yAxisPainter.setPaint(color);
		yAxisPainter.setFontColor(color);
	}

	/**
	 * A chart title, overlaid on top of the chart's own content. Off by default;
	 * calling this creates and layers a {@link TitlePainter} on first use.
	 */
	public String getTitle() {
		return titlePainter == null ? null : titlePainter.getData();
	}

	public void setTitle(String title) {
		if (titlePainter == null) {
			titlePainter = new TitlePainter(title);
			addChartPainter(titlePainter, false, false);
		} else
			titlePainter.setData(title);
	}

	@Override
	public void numberIntervalChanged(NumberIntervalChangedEvent event) {
		NumberInterval newTimeInterval = event.getNewNumberInterval();

		setXAxisMinValue(newTimeInterval.getStart().longValue());
		setXAxisMaxValue(newTimeInterval.getEnd().longValue());

		repaint();
		revalidate();
	}

	public List<NumberIntervalChangeListener> getTimeIntervalListeners() {
		return timeIntervalListeners;
	}

	public void addTimeIntervalListener(NumberIntervalChangeListener timeIntervalListener) {
		if (this.timeIntervalListeners.contains(timeIntervalListener))
			this.timeIntervalListeners.remove(timeIntervalListener);

		if (timeIntervalListener.equals(this))
			throw new IllegalArgumentException("instance listening to itself");

		this.timeIntervalListeners.add(timeIntervalListener);
	}

}
