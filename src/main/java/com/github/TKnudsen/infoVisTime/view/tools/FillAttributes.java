package com.github.TKnudsen.infoVisTime.view.tools;

import java.awt.Color;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.List;

/**
 * <p>
 * Configuration and computed geometry for a single value-banded fill region
 * beneath a time series line: the band's data boundaries and color, plus the
 * {@link Path2D} fill shapes and baseline {@link Line2D} segments computed
 * from it by {@code FillAreaRenderer}.
 * </p>
 *
 * @version 1.02 refactored in May 2026
 * @since 2016
 */
public class FillAttributes {

	/** Lower data boundary of the fill band. NaN means use the axis minimum. */
	private double fillLevelMin = Double.NaN;

	/** Upper data boundary of the fill band. NaN means use the axis maximum. */
	private double fillLevelMax = Double.NaN;

	/** Color used to fill the band area. Null means no fill is drawn. */
	private Color fillPathColor = null;

	private List<Path2D> fillPaths = null;
	private List<Line2D> fillBaseLines = null;

	/** Creates a band spanning the full axis range with no fill color. */
	public FillAttributes() {
	}

	/**
	 * Creates a band with only a lower boundary configured.
	 *
	 * @param fillLevelMin lower data boundary; NaN to use the axis minimum
	 */
	public FillAttributes(double fillLevelMin) {
		this.fillLevelMin = fillLevelMin;
	}

	/**
	 * Creates a fully configured band.
	 *
	 * @param fillLevelMin  lower data boundary; NaN to use the axis minimum
	 * @param fillLevelMax  upper data boundary; NaN to use the axis maximum
	 * @param fillPathColor fill color; null to draw no fill
	 */
	public FillAttributes(double fillLevelMin, double fillLevelMax, Color fillPathColor) {
		this.fillLevelMin = fillLevelMin;
		this.fillLevelMax = fillLevelMax;
		this.fillPathColor = fillPathColor;
	}

	public double getFillLevelMin() {
		return fillLevelMin;
	}

	public void setFillLevelMin(double fillLevelMin) {
		this.fillLevelMin = fillLevelMin;
	}

	public double getFillLevelMax() {
		return fillLevelMax;
	}

	public void setFillLevelMax(double fillLevelMax) {
		this.fillLevelMax = fillLevelMax;
	}

	public Color getFillPathColor() {
		return fillPathColor;
	}

	public void setFillPathColor(Color color) {
		this.fillPathColor = color;
	}

	public List<Path2D> getFillPaths() {
		return fillPaths;
	}

	public void setFillPaths(List<Path2D> fillPaths) {
		this.fillPaths = fillPaths;
	}

	public List<Line2D> getFillBaseLines() {
		return fillBaseLines;
	}

	public void setFillBaseLines(List<Line2D> fillBaseLines) {
		this.fillBaseLines = fillBaseLines;
	}
}
