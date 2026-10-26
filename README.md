#infoVisTime

A library for time-oriented information visualization -- axis painters, duration/interval
painters, and time-series chart painters -- built on top of infoVis and consuming timeSeries
data.

## Architecture

Every visualization in this library follows the same three-tier pattern:

- **Painters** (`view.painters.**`) do the actual drawing. Each one is composed, not
  axis-owning: it draws itself into whatever rectangle and position-encoding function it is
  given, and has no opinion of its own about axes, fonts, borders, or interactivity. A
  painter alone is not directly usable in a Swing UI.
- **Charts** (`view.panels.**`, most named `...Chart`) are the ready-to-use Swing panels.
  Each chart owns the axes (x/y position encoding, axis painters, legends), builds whatever
  painter(s) it needs in its own constructor, and registers them via `addChartPainter(...)`.
  A chart is a `JPanel` and can be dropped straight into any Swing layout. `TimeSeriesChart`
  is the shared base for all of them.
- **Testers** (`view.**.test.*Tester`) are manual, `main()`-method demo classes -- one per
  chart -- that build synthetic data, construct the chart, and drop it into an `SVGFrame`
  via `SVGFrameTools.dropSVGFrame(...)`. Run one directly to see what a chart looks like;
  they are the fastest way to sanity-check a change.

Given a painter, its chart is the pairing application code should reach for first -- charts
exist specifically so application code never has to wire axis painters, position-encoding
functions, or `addChartPainter` calls by hand.

## Univariate time series

For a single time series (`ITimeSeriesUnivariate`/`ITimeSeries<? extends Double>`).

| Painter | Chart | Tester | What it draws |
|---|---|---|---|
| `TimeSeriesPainter` | -- | -- | Base line/dot/fill painter; no selection. |
| `TimeSeriesPainterWithPointSelection` | `TimeSeriesUnivariateChart` | `TimeSeriesUnivariateChartTester` | The standard single-series chart, with timestamp-level selection. |
| `TimeSeriesPainterWithSeriesSelection` | (used inside `TimeSeriesBundleChartWithSeriesSelection`) | -- | Whole-series selection; only meaningful when several such painters share one bundle chart. |
| `AreaChartPainter` | `AreaChart` | `AreaChartTester` | A line with its value-banded fill enabled by default. |
| `LineChartPainter` | `LineChart` | `LineChartTester` | A plain named line-chart type -- `TimeSeriesPainter` already draws a line; this just gives "line chart" its own class to construct. |
| `HorizonGraphPainter` | `HorizonGraphChart` | `HorizonGraphChartTester` | Folds large excursions into repeated, differently colored horizontal bands instead of needing more vertical space (Reijner, 2008). |
| `MirroredHorizonGraphPainter` | `MirroredHorizonGraphChart` | (same tester) | The horizon-graph variant that folds negative excursions onto the same vertical space as positive ones, using color alone to carry sign (Heer/Kong/Agrawala, CHI 2009). |

`TimeSeriesUnivariateCharts` is a small factory (not a `Chart` itself) with two convenience
methods around `TimeSeriesUnivariateChart`: `create(attribute, ts)` builds a titled,
zero-anchored chart; `createWithAdaptiveGranularity(ts, color)` picks the x-axis time
granularity from the series' own time span.

### Uncertainty bands

A main series plus a lower- and upper-bound series of the same length (e.g. a confidence
interval or forecast range) -- technically three series, but built around one primary line,
so grouped here rather than under multivariate.

| Painter | Chart | Tester | What it draws |
|---|---|---|---|
| `ValueUncertaintyRangePainter` | `ValueUncertaintyRangeChart` | -- | Abstract base; draws the main line, delegates the bounds to a subclass. |
| `ArrowValueUncertaintyRangePainter` | `ArrowValueUncertaintyRangeChart` | `ArrowValueUncertaintyRangeChartTester` | Each bound drawn as a straight arrow from the main point to the bound point at the same timestamp. |
| `LineChartValueUncertaintyRangePainter` | `LineChartValueUncertaintyRangeChart` | `LineChartValueUncertaintyRangeChartTester` | Both bounds drawn as ordinary connected lines -- three lines on one chart. |

## Bundle time series

For a bundle of time series (`List<ITimeSeriesUnivariate>`, or `ITimeSeriesMultivariate` as a
convenience constructor overload that's unwrapped to the same list -- none of this package
does genuine joint/correlated multivariate analysis, it's bundle-of-univariate-series
processing throughout, which is why the package is named `bundle`, not `multivariate`).

| Painter | Chart | Tester | What it draws |
|---|---|---|---|
| `TimeSeriesBundlePainter` | `TimeSeriesBundleRepresentantChart` | `TimeSeriesBundleRepresentantChartTester` | An optional representant series plus a supporting bundle (e.g. moving averages), with per-series fills and shape attributes. |
| `TimeSeriesBundleQuantilesMeanPainter` | `TimeSeriesBundleQuantilesMeanChart` | `TimeSeriesBundleQuantilesMeanChartTester` | Derives a lower-quantile/mean/upper-quantile 3-line band from the bundle, with an optional shaded 25/75% quartile region. |
| `TimeSeriesBundleMinMaxQuartilesMeanPainter` | `TimeSeriesBundleMinMaxQuartilesMeanChart` | `TimeSeriesBundleMinMaxQuartilesMeanChartTester` | The quantiles-mean painter pinned to min/mean/max, with quartile shading always on. |
| `TimeSeriesBoxPlotPainter` | `TimeSeriesBoxPlotChart` | `TimeSeriesBoxPlotChartTester` | One vertical box plot per time bin, summarizing the bundle's value distribution over time instead of drawing individual lines. |
| `StackedAreaChartPainter` | `StackedAreaChart` | `StackedAreaChartTester` | Each series' cumulative sum stacked on top of the ones before it -- a classic stacked area chart. Requires non-negative values. |

`TimeSeriesBundleChart` is a different kind of bundle chart: rather than one
composite painter, it draws one independent, individually selectable
`TimeSeriesPainterWithPointSelection` per series in the bundle -- useful when every series
should remain its own selectable entity rather than being folded into a derived summary.
`TimeSeriesBundleChartWithPointSelection` and
`TimeSeriesBundleChartWithSeriesSelection` add selection at the timestamp and
whole-series granularity respectively, with matching testers
(`TimeSeriesBundleChartWithPointSelectionTester`/
`TimeSeriesBundleChartWithSeriesSelectionTester`).

`TimeSeriesJuxtaposedChart` (`view.panels.bundle.juxtaposed`) lays out one `LineChart` per
series in a bundle, one row below another, sharing a joint x-axis world range so a given
pixel column represents the same point in time in every row.

## Axis painters and shared tools

`view.painters.axis` holds the x-axis painters shared across every chart above
(`ImportantTimeStampsPainter`, `TimeAxisPainterDiagonal`, `DurationAxisPainter`,
`TimeAxisTools`/`TimeAxisPainterType` for picking one by name) plus their own tester,
`TimeAxisPaintersTester`. `view.tools` holds `FillAreaTools`/`FillAttributes`
(value-banded fill computation and rendering, shared by every painter above that supports
`setFillTimeSeries`) and `AreaFillPathTools` (fills the area between two series, or between
one series and the chart floor). `view.viewTransformation.ViewTransformationTools` maps
world-space series data to screen points.

### Categorical frame timelines

`CategoricalTimelinePainter` draws contiguous categorical frame cells from category
and color providers, with null colors leaving the background visible. It supports
empty and single-frame inputs and includes the final frame cell. Use
`FrameTimelineGeometry` for the same boundaries, pointer hit testing and cursor
centers in coordinated views. Rendering remains independent of motion-capturing,
classification and clustering model implementations.
