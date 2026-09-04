package com.github.TKnudsen.infoVisTime.view.panels.interval;

import java.awt.Graphics2D;

import com.github.TKnudsen.ComplexDataObject.data.time.TimeInterval;
import com.github.TKnudsen.infoVis.view.interaction.ISelectionVisualizer;
import com.github.TKnudsen.infoVis.view.interaction.handlers.MouseButton;
import com.github.TKnudsen.infoVis.view.interaction.handlers.PanningOneAxisHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.SelectionHandler;
import com.github.TKnudsen.infoVis.view.interaction.handlers.ZoomingHandler;
import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVis.view.painters.axis.numerical.XAxisNumericalPainter;
import com.github.TKnudsen.infoVisTime.view.painters.interval.AbstractTimeIntervalsPainter;

import de.javagl.selection.SelectionEvent;
import de.javagl.selection.SelectionListener;
import de.javagl.selection.SelectionModel;
import de.javagl.selection.SelectionModels;

/**
 * <p>
 * Factory/wiring utilities for {@link TimeIntervalsChart}, mirroring {@code
 * ScatterPlots}' role for {@code ScatterPlot} in the {@code infoVis} project:
 * one {@code addXxx} method per kind of interactivity, attached to an
 * already-constructed chart, rather than a single "wire everything" helper --
 * a caller wanting only zoom, or only selection, doesn't have to take the
 * rest.
 * </p>
 *
 * @since 2026
 */
public class TimeIntervalsCharts {

	private TimeIntervalsCharts() {
	}

	/**
	 * Attaches right-drag panning to {@code chart}, clamped to
	 * {@code [worldGlobalMin, worldGlobalMax]}.
	 *
	 * @return the handler, in case the caller wants to add further
	 *         {@link com.github.TKnudsen.infoVis.view.interaction.event.NumberIntervalChangeListener}s
	 *         (e.g. to link several charts to the same pan gesture)
	 */
	public static PanningOneAxisHandler addPanning(TimeIntervalsChart<?> chart, long worldGlobalMin,
			long worldGlobalMax) {
		AbstractTimeIntervalsPainter painter = chart.getPainter();

		PanningOneAxisHandler panningHandler = new PanningOneAxisHandler(worldGlobalMin, worldGlobalMax,
				painter.getXPositionEncodingFunction(), MouseButton.RIGHT);
		panningHandler.attachTo(chart);
		panningHandler.addNumberIntervalListener(painter);

		return panningHandler;
	}

	/**
	 * Attaches mouse-wheel zooming (double-click to reset) to {@code chart},
	 * clamped to {@code [worldGlobalMin, worldGlobalMax]}.
	 *
	 * @return the handler, in case the caller wants to add further
	 *         {@link com.github.TKnudsen.infoVis.view.interaction.event.NumberIntervalChangeListener}s
	 *         (e.g. to link several charts to the same zoom gesture)
	 */
	public static ZoomingHandler addZooming(TimeIntervalsChart<?> chart, long worldGlobalMin, long worldGlobalMax) {
		AbstractTimeIntervalsPainter painter = chart.getPainter();

		ZoomingHandler zoomingHandler = new ZoomingHandler(worldGlobalMin, worldGlobalMax,
				painter.getXPositionEncodingFunction());
		zoomingHandler.attachTo(chart);
		zoomingHandler.addNumberIntervalListener(painter);

		return zoomingHandler;
	}

	/**
	 * Replaces {@code chart}'s x-axis painter -- a thin passthrough to {@link
	 * AbstractTimeIntervalsPainter#setXAxisPainter}, kept here too (redundant
	 * with calling it on {@code chart.getPainter()} directly) purely for
	 * discoverability: a caller already reaching for {@code TimeIntervalsCharts}
	 * to configure a chart shouldn't have to know to drop back down to the
	 * painter for this one setting.
	 */
	public static void setXAxisPainter(TimeIntervalsChart<?> chart, XAxisNumericalPainter<Long> xAxisPainter) {
		chart.getPainter().setXAxisPainter(xAxisPainter);
	}

	/**
	 * Attaches left-drag rectangle selection to {@code chart}, resolving the
	 * drag to the {@link TimeInterval}s it spans, in a fresh
	 * {@link SelectionModel}. See {@link #addSelection(TimeIntervalsChart,
	 * SelectionModel)}.
	 *
	 * @return the fresh selection model, so the caller can read/drive the
	 *         selection from elsewhere (e.g. link it to other views)
	 */
	public static SelectionModel<TimeInterval> addSelection(TimeIntervalsChart<?> chart) {
		SelectionModel<TimeInterval> selectionModel = SelectionModels.create();
		addSelection(chart, selectionModel);
		return selectionModel;
	}

	/**
	 * Attaches left-drag rectangle selection to {@code chart} against a given
	 * {@code selectionModel} -- use this overload to share one selection across
	 * several charts. Draws the transient dashed selection rectangle on
	 * {@code chart} itself; if its painter additionally implements
	 * {@link ISelectionVisualizer} (e.g. {@code TimeIntervalsGanttPainter}, which
	 * highlights each selected row directly), also wires
	 * {@code setSelectedFunction} to {@code selectionModel}, and repaints
	 * {@code chart} whenever the selection changes from any source.
	 */
	public static void addSelection(TimeIntervalsChart<?> chart, SelectionModel<TimeInterval> selectionModel) {
		AbstractTimeIntervalsPainter painter = chart.getPainter();

		SelectionHandler<TimeInterval> selectionHandler = new SelectionHandler<>(selectionModel);
		selectionHandler.attachTo(chart);
		selectionHandler.setRectangleSelection(painter);

		chart.addChartPainter(new ChartPainter() {
			@Override
			public void draw(Graphics2D g2) {
				selectionHandler.draw(g2);
			}
		});

		if (painter instanceof ISelectionVisualizer) {
			@SuppressWarnings("unchecked")
			ISelectionVisualizer<TimeInterval> selectionVisualizer = (ISelectionVisualizer<TimeInterval>) painter;
			selectionVisualizer.setSelectedFunction(selectionModel::isSelected);
		}

		selectionModel.addSelectionListener(new SelectionListener<TimeInterval>() {
			@Override
			public void selectionChanged(SelectionEvent<TimeInterval> selectionEvent) {
				chart.repaint();
				chart.revalidate();
			}
		});
	}
}
