
package com.aquasense.util;

import java.awt.Color;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

public class ChartGenerator {

    // Create dataset
    private static DefaultCategoryDataset createDataset(
            Map<String, Double> usageData) {

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (Map.Entry<String, Double> entry
                : usageData.entrySet()) {

            dataset.addValue(
                (Number)entry.getValue(),
                "Water Usage",
                entry.getKey()
            );
        }

        return dataset;
    }

    // Generate Line Chart
    public static JFreeChart createLineChart(
            Map<String, Double> usageData) {

        JFreeChart chart = ChartFactory.createLineChart(
            "Monthly Water Usage Trend",
            "Month",
            "Water Usage (m3)",
            createDataset(usageData),
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        );

        CategoryPlot plot = chart.getCategoryPlot();

        LineAndShapeRenderer renderer =
                new LineAndShapeRenderer(true, true);

        renderer.setSeriesPaint(
            0, new Color(41, 128, 185)
        );

        renderer.setSeriesStroke(
            0, new java.awt.BasicStroke(3.0f)
        );

        plot.setRenderer(renderer);

        applyChartStyle(chart);

        return chart;
    }

    // Generate Bar Chart
    public static JFreeChart createBarChart(
            Map<String, Double> usageData) {

        JFreeChart chart = ChartFactory.createBarChart(
            "Monthly Water Usage Comparison",
            "Month",
            "Water Usage (m3)",
            createDataset(usageData),
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        );

        CategoryPlot plot = chart.getCategoryPlot();

        BarRenderer renderer =
                (BarRenderer) plot.getRenderer();

        renderer.setSeriesPaint(
            0, new Color(41, 128, 185)
        );

        renderer.setShadowVisible(false);

        renderer.setBarPainter(
            new org.jfree.chart.renderer.category
                .StandardBarPainter()
        );

        applyChartStyle(chart);

        return chart;
    }

    // Apply common chart design
    private static void applyChartStyle(JFreeChart chart) {
        com.aquasense.view.Theme.styleChart(chart);
        if (true) {
            return;   // dark futuristic style from Theme
        }

        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(Color.WHITE);

        plot.setRangeGridlinePaint(
            new Color(220, 220, 220)
        );

        plot.setOutlineVisible(false);

        org.jfree.chart.axis.NumberAxis rangeAxis =
            (org.jfree.chart.axis.NumberAxis)
            plot.getRangeAxis();

        rangeAxis.setAutoRangeIncludesZero(true);
    }
}
