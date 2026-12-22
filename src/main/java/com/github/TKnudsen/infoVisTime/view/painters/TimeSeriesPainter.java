package com.github.TKnudsen.infoVisTime.view.painters;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

import com.github.TKnudsen.ComplexDataObject.model.tools.StatisticsSupport;
import com.github.TKnudsen.infoVis.view.interaction.ITooltip;
import com.github.TKnudsen.infoVis.view.painters.ChartPainter;
import com.github.TKnudsen.infoVis.view.tools.DisplayTools;
import com.github.TKnudsen.infoVis.view.tools.ToolTipTools;
import com.github.TKnudsen.infoVis.view.visualChannels.position.IPositionEncodingFunction;
import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunction;
import com.github.TKnudsen.infoVis.view.visualChannels.position.PositionEncodingFunctionListener;
import com.github.TKnudsen.infoVis.view.visualChannels.position.x.IXPositionEncoding;
import com.github.TKnudsen.infoVis.view.visualChannels.position.y.IYPositionEncoding;
import com.github.TKnudsen.infoVis.view.visualChannels.size.ISizeEncoding;
import com.github.TKnudsen.infoVis.view.visualChannels.size.impl.ConstantSizeEncodingFunction;
import com.github.TKnudsen.infoVisTime.view.interfaces.IVisualAggregationX;
import com.github.TKnudsen.infoVisTime.view.tools.FillAreaTools;
import com.github.TKnudsen.infoVisTime.view.tools.FillAttributes;
import com.github.TKnudsen.infoVisTime.view.viewTransformation.ViewTransformationTools;
import com.github.TKnudsen.timeseries.data.ITimeSeries;

/**
 * <p>
 * Basic painter for time series data, with no element-level selection support.
 * {@link TimeSeriesPainterWithPointSelection} and
 * {@link TimeSeriesPainterWithSeriesSelection} extend this with selection at
 * the timestamp and whole-series granularity respectively.
 * </p>
 *
 * @version 3.1 revised in September 2026
 * @since 2009
 */
public class TimeSeriesPainter extends ChartPainter
		implements IXPositionEncoding, IVisualAggregationX, IYPositionEncoding, ISizeEncoding<Point2D>, ITooltip {

	/**
	 * calculates the size of a point with respect to the current dimensions of the
	 * context
	 *
	 * @param viewWidth
	 * @param viewHeight
	 * @return
	 */
	public static double calculatePointSize(double viewWidth, double viewHeight) {
		return Math.max(3, Math.min(viewWidth, viewHeight) * 0.006);
	}

	// input data
	protected final ITimeSeries<? extends Double> timeSeries;

	// screen coordinates of input data
	// maybe a Map<Long,Point2D> would ease selection drawing
	// protected (not private): subclasses that overlay auxiliary series mapped
	// through the same position encoding (e.g. an uncertainty band's lower/upper
	// bound lines) need to read the main series' own screen points to draw
	// anything relative to them (see uncertainty.ValueUncertaintyRangePainter).
	protected List<Point2D> timeSeriesScreenData;
	private boolean drawPath = true;
	private boolean drawDots = false;

	protected final List<Point2D> timeSeriesNaNScreenData = new CopyOnWriteArrayList<>();
	private boolean drawNaN = true;
	private Paint NaNPaint = Color.RED;

	// value-banded fill support (mirrors TimeSeriesUnivariatePainter's fill API)
	private boolean fillTimeSeries = false;
	private boolean fillTimeSeriesDrawPathLine = true;
	private final FillAttributes referenceFillAttributes = new FillAttributes();
	private final List<FillAttributes> fillAttributesList = new CopyOnWriteArrayList<>(
			List.of(referenceFillAttributes));

	// visual position mappings
	private IPositionEncodingFunction xPositionEncodingFunction;
	private IPositionEncodingFunction yPositionEncodingFunction;
	protected boolean externalXPositionEncodingFunction = false;
	protected boolean externalYPositionEncodingFunction = false;

	// listening to yPositionEncodingFunctions
	private final PositionEncodingFunctionListener myPositionEncodingFunctionListener = () -> setRectangle(getRectangle());

	private Function<? super Point2D, Double> sizeEncodingFunction = new ConstantSizeEncodingFunction<>(3);

	private boolean enableVisualAggregationX = true;

	private boolean toolTipping = true;

	// selection
	private Function<? super Long, Boolean> selectedFunctionLong;
	private boolean useSelectionColor = true;
	private Paint selectionColor = new Color(60, 110, 180);

	// level of detail
	private boolean allowStrokeLOD = true;

	public TimeSeriesPainter(ITimeSeries<? extends Double> timeSeries) {
		this.timeSeries = timeSeries;

		initializePositionEncodingFunctions();
	}

	private void initializePositionEncodingFunctions() {
		StatisticsSupport xStatistics = new StatisticsSupport(timeSeries.getTimestamps());
		double[] valueRange = ViewTransformationTools.getObservedValueRange(List.of(timeSeries));

		// use dummy axis scaling for NaN values only to make painter more robust
		double minX = (Double.isNaN(xStatistics.getMin())) ? 0.0 : xStatistics.getMin();
		double maxX = (Double.isNaN(xStatistics.getMax())) ? 1.0 : xStatistics.getMax();
		this.xPositionEncodingFunction = new PositionEncodingFunction(minX, maxX, 0d, 1d);
		this.xPositionEncodingFunction.addPositionEncodingFunctionListener(myPositionEncodingFunctionListener);

		// use dummy axis scaling for NaN values only to make painter more robust
		double minY = valueRange[0];
		double maxY = valueRange[1];
		this.yPositionEncodingFunction = new PositionEncodingFunction(minY, maxY, 0d, 1d, true);
		this.yPositionEncodingFunction.addPositionEncodingFunctionListener(myPositionEncodingFunctionListener);
	}

	@Override
	public void setRectangle(Rectangle2D rectangle) {
		super.setRectangle(rectangle);

		if (rectangle == null)
			return;

		if (!externalXPositionEncodingFunction)
			updateXPositionEncoding(rectangle);
		if (!externalYPositionEncodingFunction)
			updateYPositionEncoding(rectangle);

		// lazy variant to save time in the initialization phase
		timeSeriesScreenData = null;

		refreshNaNScreenData(timeSeries, timeSeriesNaNScreenData);

		// stroke width...
		if (allowStrokeLOD) {
			float size_ = (float) (Math.max(1, Math.min(getRectangle().getWidth(), getRectangle().getHeight()) / 150));
			this.stroke = new BasicStroke(size_, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
		}
	}

	private final void updateXPositionEncoding(Rectangle2D rectangle) {
		if (rectangle == null)
			return;

		this.xPositionEncodingFunction.setMinPixel(rectangle.getMinX());
		this.xPositionEncodingFunction.setMaxPixel(rectangle.getMaxX());
	}

	private final void updateYPositionEncoding(Rectangle2D rectangle) {
		if (rectangle == null)
			return;

		this.yPositionEncodingFunction.setMinPixel(rectangle.getMinY());
		this.yPositionEncodingFunction.setMaxPixel(rectangle.getMaxY());
	}

	/**
	 * calculates the NaN screen coordinates for the time series given in world
	 * coordinates.
	 *
	 * @param timeSeries
	 * @param targetTimeSeriesNaNScreenData
	 */
	protected final void refreshNaNScreenData(ITimeSeries<? extends Double> timeSeries,
			final List<Point2D> targetTimeSeriesNaNScreenData) {

		targetTimeSeriesNaNScreenData.clear();

		if (timeSeries == null)
			return;

		long lastNaN = Long.MIN_VALUE;

		for (int i = 0; i < timeSeries.size(); i++) {
			Long l = timeSeries.getTimestamp(i);
			Double d = timeSeries.getValue(i);

			if (ViewTransformationTools.isObservedValue(timeSeries, d))
				continue;

			if (l == lastNaN)
				continue;

			targetTimeSeriesNaNScreenData.add(new Point2D.Double(getXPixelValue(l), getChartRectangle().getCenterY()));

			lastNaN = l;
		}
	}

	@Override
	public void draw(Graphics2D g2) {
		if (getChartRectangle() == null)
			return;
		Graphics2D graphics = (Graphics2D) g2.create();
		try {
			super.draw(graphics);
			drawChart(graphics, isDrawPath(), isDrawDots());
			if (drawNaN)
				drawNaNs(graphics);
			drawSelection(graphics);
		} finally {
			graphics.dispose();
		}
	}

	private void drawSelection(Graphics2D g2) {
		Paint c = g2.getPaint();
		Stroke s = g2.getStroke();

		if (selectedFunctionLong != null)
			for (int i = 0; i < timeSeries.size(); i++) {
				Long l = timeSeries.getTimestamp(i);
				if (Boolean.TRUE.equals(selectedFunctionLong.apply(l))) {
					Double d = timeSeries.getValue(i);

					Point2D point = null;
					if (!ViewTransformationTools.isObservedValue(timeSeries, d))
						point = new Point2D.Double(getXPixelValue(l), getChartRectangle().getCenterY());
					else
						point = new Point2D.Double(getXPixelValue(l), getYPixelValue(d));

					if (!point2DInChartRectangle(point))
						continue;

					double radius = sizeEncodingFunction.apply(point);
					Paint color = (useSelectionColor) ? getSelectionColor() : getPaint();
					g2.setPaint(color);
					DisplayTools.drawPoint(g2, point.getX(), point.getY(), radius, true);
				}
			}

		g2.setStroke(s);
		g2.setPaint(c);
	}

	/**
	 * draw the time series line chart
	 *
	 * @param g2
	 * @param drawPath
	 * @param drawDots
	 */
	public void drawChart(Graphics2D g2, boolean drawPath, boolean drawDots) {
		if (getChartRectangle() == null)
			return;

		Color c = g2.getColor();
		Stroke s = g2.getStroke();

		if (timeSeriesScreenData == null) {
			timeSeriesScreenData = ViewTransformationTools.calculateScreenData(timeSeries, xPositionEncodingFunction,
					yPositionEncodingFunction);
			if (enableVisualAggregationX)
				timeSeriesScreenData = ViewTransformationTools.calculateScreenDataAggregation(timeSeriesScreenData);

			if (fillTimeSeries)
				for (FillAttributes fillAttributes : fillAttributesList)
					FillAreaTools.updatePaths(fillAttributes, timeSeriesScreenData, getChartRectangle(),
							yPositionEncodingFunction.getMinWorldValue().doubleValue(),
							yPositionEncodingFunction.getMaxWorldValue().doubleValue(), yPositionEncodingFunction,
							false);
		}

		if (fillTimeSeries)
			for (FillAttributes fillAttributes : fillAttributesList)
				FillAreaTools.draw(g2, fillAttributes, fillTimeSeriesDrawPathLine,
						getPaint() instanceof Color ? (Color) getPaint() : null);

		drawScreenPoints(g2, timeSeriesScreenData, getPaint(), stroke, drawPath);

		if (drawDots)
			drawScreenDots(g2, timeSeriesScreenData, getPaint());

		g2.setStroke(s);
		g2.setColor(c);
	}


	/** Draws series dots using the same sizing and bounds policy for all bundles. */
	protected void drawScreenDots(Graphics2D g2, List<Point2D> points, Paint paint) {
		Paint savedPaint = g2.getPaint();
		g2.setPaint(paint);
		for (Point2D point : points)
			if (point2DInChartRectangle(point))
				DisplayTools.drawPoint(g2, point.getX(), point.getY(), sizeEncodingFunction.apply(point), true);
		g2.setPaint(savedPaint);
	}

	/** Maps an auxiliary series through the shared encoding, retaining missing-value gaps. */
	protected List<Point2D> mapToScreenPoints(ITimeSeries<? extends Double> series) {
		return ViewTransformationTools.calculateScreenData(series, xPositionEncodingFunction, yPositionEncodingFunction);
	}

	/** Draws original segment geometry through the chart clip, breaking paths at missing observations. */
	protected void drawScreenPoints(Graphics2D g2, List<Point2D> points, Paint paint, Stroke lineStroke,
			boolean drawPath) {
		if (points == null || points.size() < 2 || getChartRectangle() == null)
			return;
		Graphics2D graphics = (Graphics2D) g2.create();
		try {
			graphics.clip(getChartRectangle());
			graphics.setPaint(paint);
			graphics.setStroke(lineStroke);
			Path2D path = new Path2D.Double();
			boolean pathBroken = true;
			for (int i = 0; i < points.size() - 1; i++) {
				Point2D from = points.get(i);
				Point2D to = points.get(i + 1);
				if (!ViewTransformationTools.isFinitePoint(from) || !ViewTransformationTools.isFinitePoint(to)) {
					pathBroken = true;
					continue;
				}
				if (drawPath) {
					if (pathBroken)
						path.moveTo(from.getX(), from.getY());
					path.lineTo(to.getX(), to.getY());
					pathBroken = false;
				} else
					DisplayTools.drawLine(graphics, from.getX(), from.getY(), to.getX(), to.getY());
			}
			if (drawPath)
				graphics.draw(path);
		} finally {
			graphics.dispose();
		}
	}

	/**
	 * draws NaNs of the given time series.
	 *
	 * @param g2
	 */
	private final void drawNaNs(Graphics2D g2) {
		for (int i = 0; i < timeSeriesNaNScreenData.size(); i++) {
			Point2D point = timeSeriesNaNScreenData.get(i);

			if (getChartRectangle().getMinX() > point.getX())
				continue;
			if (getChartRectangle().getMaxX() < point.getX())
				continue;

			g2.setPaint(getNaNPaint());
			DisplayTools.drawPoint(g2, point.getX(), point.getY(), sizeEncodingFunction.apply(point) + 1, true);
		}
	}

	/**
	 * necessary because Rectangle2D.contains does not include borders.
	 *
	 * @param point
	 * @return
	 */
	private final boolean point2DInChartRectangle(Point2D point) {
		if (point == null)
			return false;

		if (getChartRectangle() == null)
			return false;

		if (point.getX() >= getChartRectangle().getMinX() && point.getX() <= getChartRectangle().getMaxX())
			if (point.getY() >= getChartRectangle().getMinY() && point.getY() <= getChartRectangle().getMaxY())
				return true;

		return false;
	}

	@Override
	public void setXPositionEncodingFunction(IPositionEncodingFunction xPositionEncodingFunction) {
		this.xPositionEncodingFunction.removePositionEncodingFunctionListener(myPositionEncodingFunctionListener);

		this.xPositionEncodingFunction = xPositionEncodingFunction;
		this.xPositionEncodingFunction.addPositionEncodingFunctionListener(myPositionEncodingFunctionListener);

		this.externalXPositionEncodingFunction = true;
	}

	@Override
	public void setYPositionEncodingFunction(IPositionEncodingFunction yPositionEncodingFunction) {
		this.yPositionEncodingFunction.removePositionEncodingFunctionListener(myPositionEncodingFunctionListener);

		this.yPositionEncodingFunction = yPositionEncodingFunction;
		this.yPositionEncodingFunction.addPositionEncodingFunctionListener(myPositionEncodingFunctionListener);

		this.externalYPositionEncodingFunction = true;
	}

	@Override
	public void setSizeEncodingFunction(Function<? super Point2D, Double> sizeEncodingFunction) {
		this.sizeEncodingFunction = sizeEncodingFunction;
	}

	public void setSelectedFunctionLong(Function<? super Long, Boolean> selectedFunction) {
		this.selectedFunctionLong = selectedFunction;
	}

	/**
	 * convenient functionality that does not require working with suppliers
	 *
	 * @param worldCoordinate
	 * @return
	 */
	protected final Double getXPixelValue(Long worldCoordinate) {
		return this.xPositionEncodingFunction.apply(worldCoordinate);
	}

	/**
	 * convenient functionality that does not require working with suppliers
	 *
	 * @param worldCoordinate
	 * @return
	 */
	protected final Double getYPixelValue(Double worldCoordinate) {
		return this.yPositionEncodingFunction.apply(worldCoordinate);
	}

	/**
	 * Read-only access to the full x position encoding function -- for subclasses
	 * that need more than {@link #getXPixelValue}'s single-value mapping, e.g.
	 * inverse-mapping a pixel range back to world values, or reading the encoding's
	 * current world min/max (see {@code multivariate.TimeSeriesBoxPlotPainter},
	 * which bins by pixel range rather than by a fixed timestamp step).
	 */
	protected final IPositionEncodingFunction getXPositionEncodingFunction() {
		return this.xPositionEncodingFunction;
	}

	/**
	 * Read-only access to the full y position encoding function -- see
	 * {@link #getXPositionEncodingFunction()}.
	 */
	protected final IPositionEncodingFunction getYPositionEncodingFunction() {
		return this.yPositionEncodingFunction;
	}

	public boolean isAllowStrokeLOD() {
		return allowStrokeLOD;
	}

	public void setAllowStrokeLOD(boolean allowStrokeLOD) {
		this.allowStrokeLOD = allowStrokeLOD;
	}

	@Override
	public void setStroke(BasicStroke stroke) {
		super.setStroke(stroke);

		setAllowStrokeLOD(false);
	}

	public boolean isDrawNaN() {
		return drawNaN;
	}

	public void setDrawNaN(boolean drawNaN) {
		this.drawNaN = drawNaN;
	}

	public boolean isDrawPath() {
		return drawPath;
	}

	public void setDrawPath(boolean drawPath) {
		this.drawPath = drawPath;
	}

	public boolean isDrawDots() {
		return drawDots;
	}

	public void setDrawDots(boolean drawDots) {
		this.drawDots = drawDots;
	}

	public Paint getNaNPaint() {
		return NaNPaint;
	}

	public void setNaNPaint(Paint NaNPaint) {
		this.NaNPaint = NaNPaint;
	}

	public Paint getSelectionColor() {
		return selectionColor;
	}

	public void setSelectionColor(Paint selectionColor) {
		this.selectionColor = selectionColor;
	}

	public boolean isUseSelectionColor() {
		return useSelectionColor;
	}

	public void setUseSelectionColor(boolean useSelectionColor) {
		this.useSelectionColor = useSelectionColor;
	}

	@Override
	public boolean isEnableVisualAggregationX() {
		return enableVisualAggregationX;
	}

	@Override
	public void setEnableVisualAggregationX(boolean enableVisualAggregationX) {
		this.enableVisualAggregationX = enableVisualAggregationX;
		timeSeriesScreenData = null;
	}

	@Override
	public ChartPainter getTooltip(Point p) {
		Number timeStamp = xPositionEncodingFunction.inverseMapping(p.getX());

		if (timeSeries.isEmpty())
			return null;

		if (timeStamp.longValue() < timeSeries.getFirstTimestamp()
				|| timeStamp.longValue() > timeSeries.getLastTimestamp())
			return null;

		Double value = timeSeries.getValue(timeStamp.longValue(), true);
		return ToolTipTools.getTooltipForPositionMapping1D(p, p.getY(), value, getChartRectangle());
	}

	@Override
	public boolean isToolTipping() {
		return toolTipping;
	}

	@Override
	public void setToolTipping(boolean toolTipping) {
		this.toolTipping = toolTipping;
	}

	public boolean isFillTimeSeries() {
		return fillTimeSeries;
	}

	/**
	 * Master switch for value-banded fill rendering. When enabled, every band in
	 * {@link #fillAttributesList} (at minimum {@link #referenceFillAttributes},
	 * configured via {@link #setFillPathColor}/{@link #setFillLevelMin}/
	 * {@link #setFillLevelMax}) is drawn beneath the time series line.
	 */
	public void setFillTimeSeries(boolean fillTimeSeries) {
		this.fillTimeSeries = fillTimeSeries;
		timeSeriesScreenData = null;
	}

	public Color getFillPathColor() {
		return referenceFillAttributes.getFillPathColor();
	}

	public void setFillPathColor(Color fillPathColor) {
		referenceFillAttributes.setFillPathColor(fillPathColor);
	}

	public void setFillLevelMin(double fillLevelMin) {
		referenceFillAttributes.setFillLevelMin(fillLevelMin);
		timeSeriesScreenData = null;
	}

	public void setFillLevelMax(double fillLevelMax) {
		referenceFillAttributes.setFillLevelMax(fillLevelMax);
		timeSeriesScreenData = null;
	}

	public void setFillLevel(double fillLevelMin, double fillLevelMax) {
		referenceFillAttributes.setFillLevelMin(fillLevelMin);
		referenceFillAttributes.setFillLevelMax(fillLevelMax);
		timeSeriesScreenData = null;
	}

	/**
	 * Adds an additional fill band on top of {@link #referenceFillAttributes}, e.g.
	 * for graduated multi-band shading (see {@code StockChartPainterFillFactory}).
	 */
	public void addFillAttributes(FillAttributes fillAttributes) {
		this.fillAttributesList.add(fillAttributes);
		timeSeriesScreenData = null;
	}

	public boolean isFillTimeSeriesDrawPathLine() {
		return fillTimeSeriesDrawPathLine;
	}

	public void setFillTimeSeriesDrawPathLine(boolean fillTimeSeriesDrawPathLine) {
		this.fillTimeSeriesDrawPathLine = fillTimeSeriesDrawPathLine;
	}

}
