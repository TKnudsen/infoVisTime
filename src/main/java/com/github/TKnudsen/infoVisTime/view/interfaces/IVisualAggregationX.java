package com.github.TKnudsen.infoVisTime.view.interfaces;

/**
 * <p>
 * Marks a chart painter/panel as supporting aggregation of points that land
 * on the same pixel column in x-direction (the temporal domain for a time
 * series), e.g. to collapse dense, overlapping data into a single
 * representative point per pixel.
 * </p>
 *
 * @since 2016
 */
public interface IVisualAggregationX {

	public boolean isEnableVisualAggregationX();

	public void setEnableVisualAggregationX(boolean enableVisualAggregationX);
}
