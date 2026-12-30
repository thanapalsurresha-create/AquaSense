package com.aquasense.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;

/**
 * AquaSense "futuristic" dark theme: deep navy background, glowing cyan accents.
 * All screens take their colours from here, so the look can be changed in one place.
 */
public final class Theme {
    private Theme() { }

    public static final Color BG        = new Color(6, 11, 25);      // page background (deep space navy)
    public static final Color SURFACE   = new Color(13, 22, 42);     // cards and panels
    public static final Color SURFACE_2 = new Color(20, 34, 62);     // buttons, selected rows
    public static final Color SIDEBAR   = new Color(4, 8, 20);       // dashboard menu
    public static final Color HEADER    = new Color(9, 16, 34);      // top bar
    public static final Color BORDER    = new Color(30, 64, 99);     // thin lines
    public static final Color ACCENT    = new Color(34, 211, 238);   // neon cyan
    public static final Color ACCENT_2  = new Color(168, 85, 247);   // neon purple
    public static final Color PRIMARY   = new Color(8, 145, 178);    // main buttons
    public static final Color TEXT      = new Color(226, 232, 240);  // main text
    public static final Color TEXT_MUTED = new Color(148, 163, 184); // small grey text
    public static final Color DANGER_BG = new Color(60, 12, 24);
    public static final Color DANGER_TEXT = new Color(253, 164, 175);
    public static final Color DANGER    = new Color(244, 63, 94);
    public static final Color SUCCESS   = new Color(52, 211, 153);

    /** Adds the neon cyan line under a top bar, keeping its padding. */
    public static javax.swing.border.Border glowLine(javax.swing.border.Border inner) {
        return javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT), inner);
    }

    /** Dark chart with neon cyan bars/lines. */
    public static void styleChart(JFreeChart chart) {
        chart.setBackgroundPaint(SURFACE);
        if (chart.getTitle() != null) {
            chart.getTitle().setPaint(TEXT);
            chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 16));
        }
        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(SURFACE);
            chart.getLegend().setItemPaint(TEXT);
        }
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(SURFACE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(BORDER);
        plot.setRangeGridlineStroke(new BasicStroke(0.8f));
        plot.getDomainAxis().setTickLabelPaint(TEXT_MUTED);
        plot.getDomainAxis().setLabelPaint(TEXT);
        plot.getDomainAxis().setAxisLinePaint(BORDER);
        plot.getRangeAxis().setTickLabelPaint(TEXT_MUTED);
        plot.getRangeAxis().setLabelPaint(TEXT);
        plot.getRangeAxis().setAxisLinePaint(BORDER);
        plot.getRenderer().setSeriesPaint(0, ACCENT);
    }
}
