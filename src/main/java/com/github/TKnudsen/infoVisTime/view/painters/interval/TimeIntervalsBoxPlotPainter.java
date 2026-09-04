package com.github.TKnudsen.infoVisTime.view.painters.interval;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;
import com.github.TKnudsen.infoVis.view.chartLayouts.GridChartRectangleLayout;
import com.github.TKnudsen.infoVis.view.painters.boxplot.BoxPlotVerticalPainter;

/**
 * <p>
 * Bins the time axis into evenly spaced columns and draws one box plot per bin,
 * each summarizing the distribution of per-pixel {@link TimeInterval} overlap
 * counts within that bin -- a row of box plots along the time axis, mirroring
 * {@link com.github.TKnudsen.infoVisTime.view.painters.multivariate.TimeSeriesBoxPlotPainter}'s
 * binning approach. 1:1 replacement for {@code TimeIntervalBoxPlotPainter},
 * which instead built one box plot stretched across the whole chart -- an
 * unfinished design.
 * </p>
 *
 * <p>
 * A bin whose pixel range contains at least one selected interval is drawn in
 * {@link #getSelectionColor()} instead of its normal paint.
 * </p>
 *
 * @version 1.2 revised in September 2026 -- selected-bin highlighting
 * @since 2013
 */
public class TimeIntervalsBoxPlotPainter extends AbstractTimeIntervalsPainter {

	/** One bin's box plot, paired with the pixel range it was built from. */
	private static final class Bin {
		final int pixelStart;
		final int pixelEnd;
		final BoxPlotVerticalPainter painter;

		Bin(int pixelStart, int pixelEnd, BoxPlotVerticalPainter painter) {
			this.pixelStart = pixelStart;
			this.pixelEnd = pixelEnd;
			this.painter = painter;
		}
	}

	private List<Bin> bins;
	private double barWidthMin = 8.0;
	private double barSpacingMin = 2.5;

	public TimeIntervalsBoxPlotPainter(long startTime, long endTime, List<TimeInterval> intervals) {
		super(startTime, endTime, intervals);
	}

	public TimeIntervalsBoxPlotPainter(List<TimeInterval> intervals) {
		super(intervals);
	}

	@Override
	protected void drawContent(Graphics2D g2) {
		if (bins == null)
			return;

		boolean[] selectedOverlap = computePixelHasSelectedOverlap();

		for (Bin bin : bins) {
			boolean selected = false;
			for (int px = bin.pixelStart; px < bin.pixelEnd && !selected; px++)
				selected = selectedOverlap[px];

			bin.painter.setPaint(selected ? getSelectionColor() : getPaint());
			bin.painter.draw(g2);
		}
	}

	/**
	 * Bins the time axis into evenly spaced columns (mirroring
	 * {@link com.github.TKnudsen.infoVisTime.view.painters.multivariate.TimeSeriesBoxPlotPainter}'s
	 * approach) and draws one box plot per bin, summarizing the distribution of
	 * per-pixel interval-overlap counts ({@link #pixelColorArray}) within that bin
	 * -- i.e. how the local overlap count varies within the bin, not a single box
	 * plot stretched across the whole chart.
	 */
	@Override
	protected void refreshVisualization() {
		int binCount = Math.max(1, (int) (innerRectangle.getWidth() / (barWidthMin + barSpacingMin)));

		GridChartRectangleLayout gridRectangleLayout = new GridChartRectangleLayout(binCount, 1, barSpacingMin);
		gridRectangleLayout.setRectangle(innerRectangle);

		bins = new ArrayList<>();

		for (Rectangle2D[] row : gridRectangleLayout.getRectangleMatrix()) {
			Rectangle2D r = row[0];

			int pxStart = Math.max(0, (int) r.getMinX());
			int pxEnd = Math.min(pixelColorArray.length, (int) r.getMaxX());
			if (pxStart >= pxEnd)
				continue;

			List<Double> values = new ArrayList<>();
			for (int px = pxStart; px < pxEnd; px++)
				values.add((double) pixelColorArray[px]);

			BoxPlotVerticalPainter painter = new BoxPlotVerticalPainter(values);
			painter.getPositionEncodingFunction().setMinWorldValue(0.0);
			painter.getPositionEncodingFunction().setMaxWorldValue((double) Math.max(1, maxOverlayCount));
			painter.setRectangle(r);
			painter.setPaint(getPaint());
			painter.setBackgroundPaint(null);
			painter.setFill(true);
			bins.add(new Bin(pxStart, pxEnd, painter));
		}
	}

	public double getBarWidthMin() {
		return barWidthMin;
	}

	public void setBarWidthMin(double barWidthMin) {
		this.barWidthMin = barWidthMin;

		if (innerRectangle != null)
			refreshVisualization();
	}

	public double getBarSpacingMin() {
		return barSpacingMin;
	}

	public void setBarSpacingMin(double barSpacingMin) {
		this.barSpacingMin = barSpacingMin;

		if (innerRectangle != null)
			refreshVisualization();
	}

}
