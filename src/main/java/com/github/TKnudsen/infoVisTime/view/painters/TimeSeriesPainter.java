package com.github.TKnudsen.infoVisTime.view.painters;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Stroke;
import java.awt.geom.GeneralPath;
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
import com.github.TKnudsen.timeseries.operations.tools.TimeSeriesTools;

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
	private final boolean containsNaN;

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

		containsNaN = TimeSeriesTools.containsNaN(timeSeries);

		initializePositionEncodingFunctions();
	}

	private void initializePositionEncodingFunctions() {
		StatisticsSupport xStatistics = new StatisticsSupport(timeSeries.getTimestamps());
		StatisticsSupport yStatistics = new StatisticsSupport(timeSeries.getValues());

		// use dummy axis scaling for NaN values only to make painter more robust
		double minX = (Double.isNaN(xStatistics.getMin())) ? 0.0 : xStatistics.getMin();
		double maxX = (Double.isNaN(xStatistics.getMax())) ? 1.0 : xStatistics.getMax();
		this.xPositionEncodingFunction = new PositionEncodingFunction(minX, maxX, 0d, 1d);
		this.xPositionEncodingFunction.addPositionEncodingFunctionListener(myPositionEncodingFunctionListener);

		// use dummy axis scaling for NaN values only to make painter more robust
		double minY = (Double.isNaN(yStatistics.getMin())) ? 0.0 : yStatistics.getMin();
		double maxY = (Double.isNaN(yStatistics.getMax())) ? 1.0 : yStatistics.getMax();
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

		if (containsNaN)
			refreshNaNScreenData(timeSeries, timeSeriesNaNScreenData);
		else
			timeSeriesNaNScreenData.clear();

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

			if (!Double.isNaN(d))
				continue;

			if (l == lastNaN)
				continue;

			targetTimeSeriesNaNScreenData.add(new Point2D.Double(getXPixelValue(l), getChartRectangle().getCenterY()));

			lastNaN = l;
		}
	}

	@Override
	public void draw(Graphics2D g2) {
		super.draw(g2);

		Color c = g2.getColor();

		if (drawNaN)
			drawNaNs(g2);

		drawSelection(g2);

		drawChart(g2, isDrawPath(), isDrawDots());

		g2.setColor(c);
	}

	private void drawSelection(Graphics2D g2) {
		Color c = g2.getColor();
		Stroke s = g2.getStroke();

		if (selectedFunctionLong != null)
			for (int i = 0; i < timeSeries.size(); i++) {
				Long l = timeSeries.getTimestamp(i);
				if (selectedFunctionLong.apply(l)) {
					Double d = timeSeries.getValue(i);

					Point2D point = null;
					if (Double.isNaN(d))
						point = new Point2D.Double(getXPixelValue(l), getChartRectangle().getCenterY());
					else
						point = new Point2D.Double(getXPixelValue(l), getYPixelValue(d));

					if (!point2DInChartRectangle(point))
						continue;

					double radius = sizeEncodingFunction.apply(point);
					Paint color = (useSelectionColor) ? getSelectionColor() : getPaint();
					g2.setColor((Color) color);
					DisplayTools.drawPoint(g2, point.getX(), point.getY(), radius, true);
				}
			}

		g2.setStroke(s);
		g2.setColor(c);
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

	/**
	 * Maps {@code series} to screen points through this painter's own position
	 * encoding, skipping NaN values entirely (no gap placeholder) rather than
	 * inserting one. Shared by auxiliary-series painters that map more than one
	 * series through the same encoding as the main one -- an uncertainty band's
	 * lower/upper bounds, a multivariate bundle's secondary series.
	 */
	protected List<Point2D> mapToScreenPoints(ITimeSeries<? extends Double> series) {
		List<Point2D> points = new java.util.ArrayList<>();
		for (int i = 0; i < series.size(); i++) {
			Double value = series.getValue(i);
			if (Double.isNaN(value))
				continue;
			points.add(new Point2D.Double(getXPixelValue(series.getTimestamp(i)), getYPixelValue(value)));
		}
		return points;
	}

	/**
	 * Draws {@code points} as a connected line ({@code drawPath}) or discrete
	 * segments, clamped to the chart rectangle: a segment is skipped only when both
	 * endpoints fall outside the rectangle on the same side; one that partially
	 * crosses the boundary is clamped and drawn, and a path broken by a skipped
	 * segment resumes with a fresh {@code moveTo} rather than jumping diagonally
	 * across the gap. Shared by every painter in this package that draws a
	 * screen-mapped series as a line -- the sole line-drawing algorithm, used here
	 * for the main series and by auxiliary-series painters (a multivariate bundle's
	 * secondary series, an uncertainty band's bounds) for theirs. Per-point dots
	 * are drawn by the caller, not here -- dot sizing is instance/context-specific
	 * (see this class's own {@link #drawChart}).
	 */
	protected void drawScreenPoints(Graphics2D g2, List<Point2D> points, Paint paint, Stroke lineStroke,
			boolean drawPath) {
		if (points == null || points.size() < 2 || getChartRectangle() == null)
			return;

		double xMin = getChartRectangle().getX();
		double xMax = getChartRectangle().getMaxX();
		double yMin = getChartRectangle().getY();
		double yMax = getChartRectangle().getMaxY();

		Paint savedPaint = g2.getPaint();
		Stroke savedStroke = g2.getStroke();

		g2.setPaint(paint);
		g2.setStroke(lineStroke);

		GeneralPath gp = drawPath ? new GeneralPath() : null;
		boolean pathBroken = true;

		for (int i = 0; i < points.size() - 1; i++) {
			Point2D p0 = points.get(i);
			Point2D p1 = points.get(i + 1);

			if (p0.getX() < xMin && p1.getX() < xMin || p0.getX() > xMax && p1.getX() > xMax
					|| p0.getY() < yMin && p1.getY() < yMin || p0.getY() > yMax && p1.getY() > yMax) {
				pathBroken = true;
				continue;
			}

			double x0 = Math.max(xMin, Math.min(xMax, p0.getX()));
			double y0 = Math.max(yMin, Math.min(yMax, p0.getY()));
			double x1 = Math.max(xMin, Math.min(xMax, p1.getX()));
			double y1 = Math.max(yMin, Math.min(yMax, p1.getY()));

			if (drawPath) {
				if (pathBroken) {
					gp.moveTo((float) x0, (float) y0);
					pathBroken = false;
				}
				gp.lineTo((float) x1, (float) y1);
			} else
				DisplayTools.drawLine(g2, x0, y0, x1, y1);
		}

		if (drawPath && gp != null)
			DisplayTools.drawShape(g2, gp, false);

		g2.setPaint(savedPaint);
		g2.setStroke(savedStroke);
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
