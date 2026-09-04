package com.github.TKnudsen.infoVisTime.view.panels.bundle.test;

/**
 * <p>
 * Opens every chart demonstrated individually elsewhere in this package, all
 * at once -- delegates straight to each tester's own {@code main(...)}
 * rather than reconstructing any chart itself, so this stays in sync with
 * whatever each individual tester actually demonstrates instead of drifting
 * into its own, separately-maintained copy.
 * </p>
 *
 * @since 2026
 */
public class AllBundleChartsTester {

	public static void main(String[] args) {
		TimeSeriesBundleRepresentantChartTester.main(args);
		TimeSeriesBundleQuantilesMeanChartTester.main(args);
		TimeSeriesBundleMinMaxQuartilesMeanChartTester.main(args);
		TimeSeriesBundleMinMaxMeanChartTester.main(args);
		TimeSeriesBundleMultipleQuantilesMeanChartTester.main(args);
		TimeSeriesBundleMultipleMinMaxMeanChartTester.main(args);
		TimeSeriesBoxPlotChartTester.main(args);
		StackedAreaChartTester.main(args);
		TimeSeriesBundleChartWithPointSelectionTester.main(args);
		TimeSeriesBundleChartWithSeriesSelectionTester.main(args);
	}
}
