
package com.aquasense.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;

import javax.imageio.ImageIO;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import org.jfree.chart.JFreeChart;

public class PDFReportGenerator {

    private static final Color BLUE =
        new Color(25, 75, 110);

    public static void generateReport(
            File file,
            String username,
            String state,
            String month,
            int year,
            String previousMonth,
            double currentUsage,
            double previousUsage,
            double estimatedBill,
            double projectedUsage) throws Exception {
        // projectedUsage: month-end projection for the current month, or -1 for a finished month
        boolean monthNotFinished = projectedUsage >= 0;
        double comparedUsage = monthNotFinished ? projectedUsage : currentUsage;

        Document document = new Document(
            PageSize.A4, 40, 40, 40, 40
        );

        try (FileOutputStream output =
                new FileOutputStream(file)) {

            PdfWriter.getInstance(document, output);

            document.open();

            try {

                // Font styles
                Font titleFont = new Font(
                    Font.HELVETICA, 26, Font.BOLD, BLUE
                );

                Font subtitleFont = new Font(
                    Font.HELVETICA, 15, Font.BOLD
                );

                Font sectionFont = new Font(
                    Font.HELVETICA, 13, Font.BOLD, BLUE
                );

                Font normalFont = new Font(
                    Font.HELVETICA, 11, Font.NORMAL
                );

                // Report title
                Paragraph title = new Paragraph(
                    "AQUASENSE", titleFont
                );

                title.setAlignment(Element.ALIGN_CENTER);

                document.add(title);

                Paragraph subtitle = new Paragraph(
                    "Monthly Water Usage Summary Report",
                    subtitleFont
                );

                subtitle.setAlignment(Element.ALIGN_CENTER);
                subtitle.setSpacingAfter(20);

                document.add(subtitle);

                // User information
                document.add(new Paragraph(
                    "Username: " + username, normalFont
                ));

                document.add(new Paragraph(
                    "State: " + state, normalFont
                ));

                document.add(new Paragraph(
                    "Report Period: " + month + " " + year,
                    normalFont
                ));

                document.add(new Paragraph(
                    "Data Source: AquaSense database (meter readings)", normalFont
                ));

                // Usage summary section
                Paragraph summary = new Paragraph(
                    "1. Water Usage Summary", sectionFont
                );

                summary.setSpacingBefore(20);
                summary.setSpacingAfter(10);

                document.add(summary);

                String difference = "N/A";

                if (previousUsage > 0) {

                    double percentage =
                        ((comparedUsage - previousUsage)
                        / previousUsage) * 100;

                    difference = String.format(
                        Locale.US, "%+.2f%%", percentage
                    );
                }

                // Summary table
                PdfPTable table = new PdfPTable(2);

                table.setWidthPercentage(100);
                table.setWidths(new float[]{2, 1});

                addHeaderCell(table, "Description");
                addHeaderCell(table, "Value");

                addRow(
                    table,
                    "Previous Month Usage",
                    String.format(
                        Locale.US, "%.2f m3", previousUsage
                    )
                );

                addRow(
                    table,
                    monthNotFinished ? "Current Month Usage (so far)" : "Current Month Usage",
                    String.format(
                        Locale.US, "%.2f m3", currentUsage
                    )
                );

                if (monthNotFinished) {
                    addRow(
                        table,
                        "Projected Month-End Usage",
                        String.format(
                            Locale.US, "%.2f m3", projectedUsage
                        )
                    );
                }

                addRow(
                    table,
                    monthNotFinished ? "Projected vs Last Month" : "Usage Difference",
                    difference
                );

                addRow(
                    table,
                    monthNotFinished ? "Estimated Bill (projected)" : "Estimated Bill",
                    String.format(
                        Locale.US, "RM %.2f", estimatedBill
                    )
                );

                document.add(table);

                // Chart section
                Paragraph chartTitle = new Paragraph(
                    "2. Water Usage Comparison",
                    sectionFont
                );

                chartTitle.setSpacingBefore(20);
                chartTitle.setSpacingAfter(10);

                document.add(chartTitle);

                Map<String, Double> usageData =
                    new LinkedHashMap<>();

                usageData.put(
                    previousMonth, previousUsage
                );

                usageData.put(
                    month, currentUsage
                );

                JFreeChart chart =
                    ChartGenerator.createBarChart(usageData);

                // Convert chart into image
                ByteArrayOutputStream imageOutput =
                    new ByteArrayOutputStream();

                ImageIO.write(
                    chart.createBufferedImage(800, 400),
                    "png",
                    imageOutput
                );

                Image chartImage = Image.getInstance(
                    imageOutput.toByteArray()
                );

                chartImage.scaleToFit(500, 260);

                chartImage.setAlignment(
                    Element.ALIGN_CENTER
                );

                document.add(chartImage);

                // Observation section
                Paragraph observationTitle =
                    new Paragraph(
                        "3. Usage Observation", sectionFont
                    );

                observationTitle.setSpacingBefore(15);
                observationTitle.setSpacingAfter(8);

                document.add(observationTitle);

                String observation;

                String verb = monthNotFinished ? "is heading higher than" : "has increased compared with";
                String verbDown = monthNotFinished ? "is heading lower than" : "has decreased compared with";

                if (comparedUsage > previousUsage) {

                    observation =
                        "Water usage " + verb + " the previous month." +
                        (monthNotFinished ? " (Based on the projected month-end usage.)" : "");

                } else if (comparedUsage < previousUsage) {

                    observation =
                        "Water usage " + verbDown + " the previous month." +
                        (monthNotFinished ? " (Based on the projected month-end usage.)" : "");

                } else {

                    observation =
                        "Water usage remains unchanged " +
                        "compared with the previous month.";
                }

                document.add(new Paragraph(
                    observation, normalFont
                ));

                // Footer
                Paragraph footer = new Paragraph(
                    "Generated by AquaSense System",
                    normalFont
                );

                footer.setSpacingBefore(20);

                footer.setAlignment(
                    Element.ALIGN_CENTER
                );

                document.add(footer);

            } finally {

                document.close();
            }
        }
    }

    // Add table header
    private static void addHeaderCell(
            PdfPTable table, String text) {

        Font font = new Font(
            Font.HELVETICA, 11, Font.BOLD, Color.WHITE
        );

        PdfPCell cell = new PdfPCell(
            new Phrase(text, font)
        );

        cell.setBackgroundColor(BLUE);
        cell.setPadding(10);

        table.addCell(cell);
    }

    // Add table row
    private static void addRow(
            PdfPTable table,
            String description,
            String value) {

        Font font = new Font(
            Font.HELVETICA, 11, Font.NORMAL
        );

        PdfPCell descriptionCell = new PdfPCell(
            new Phrase(description, font)
        );

        PdfPCell valueCell = new PdfPCell(
            new Phrase(value, font)
        );

        descriptionCell.setPadding(8);
        valueCell.setPadding(8);

        table.addCell(descriptionCell);
        table.addCell(valueCell);
    }
}
