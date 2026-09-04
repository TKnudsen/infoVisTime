package com.github.TKnudsen.infoVisTime.view.painters.smoothing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVisTime.view.painters.TimeSeriesPainter;
import com.github.TKnudsen.timeseries.data.univariate.ITimeSeriesUnivariate;

/**
 * Overlays a raw time series (drawn faded, thin) with its KDE-smoothed
 * counterpart (drawn opaque, bold) -- e.g. the output of {@code
 * TimeSeriesGaussianSmoother} in the timeSeries project. Delegates the actual
 * line drawing to two plain {@link TimeSeriesPainter} instances rather than
 * re-implementing it.
 *
 * @since 2026
 */
public class TimeSeriesSmoothingPainter extends ChartPainter {

	private final TimeSeriesPainter rawPainter;
	private final TimeSeriesPainter smoothedPainter;

	public TimeSeriesSmoothingPainter(ITimeSeriesUnivariate raw, ITimeSeriesUnivariate smoothed, Color rawColor,
			Color smoothedColor) {
		rawPainter = new TimeSeriesPainter(raw);
		rawPainter.setPaint(fade(rawColor));
		rawPainter.setStroke(new BasicStroke(1f));

		smoothedPainter = new TimeSeriesPainter(smoothed);
		smoothedPainter.setPaint(smoothedColor);
		smoothedPainter.setStroke(new BasicStroke(2.5f));
	}

	private static Color fade(Color color) {
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), 90);
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		rawPainter.setRectangle(rectangle);
		smoothedPainter.setRectangle(rectangle);
	}

	@Override
	public void draw(Graphics2D g2) {
		rawPainter.draw(g2);
		smoothedPainter.draw(g2);
	}

	public TimeSeriesPainter getRawPainter() {
		return rawPainter;
	}

	public TimeSeriesPainter getSmoothedPainter() {
		return smoothedPainter;
	}

}
