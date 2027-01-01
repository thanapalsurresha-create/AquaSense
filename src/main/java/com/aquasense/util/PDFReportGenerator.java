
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

    public static void generateReport(File file,String username,String state,UsageSummary x) throws Exception {
        Document document=new Document(PageSize.A4,40,40,40,40);
        try(FileOutputStream output=new FileOutputStream(file)){
            PdfWriter.getInstance(document,output);
            document.open();
            try {
                Font title=new Font(Font.HELVETICA,24,Font.BOLD,BLUE);
                Font normal=new Font(Font.HELVETICA,11,Font.NORMAL);
                document.add(new Paragraph("AQUASENSE | Monthly Water Usage",title));
                document.add(new Paragraph("User: "+username+" | State: "+state+" | Period: "+x.month,normal));
                document.add(new Paragraph("Coverage: "+x.period.description(x.month),normal));
                PdfPTable table=new PdfPTable(2);
                table.setWidthPercentage(100); table.setSpacingBefore(15); table.setWidths(new float[]{2,1});
                addHeaderCell(table,"Description");addHeaderCell(table,"Value");
                addRow(table,"Recorded/allocated usage",UsageSummary.fmt(x.period.usage,"m3"));
                addRow(table,"Previous month "+x.month.minusMonths(1)+" ("+x.previousSource+")",UsageSummary.fmt(x.previous,"m3"));
                addRow(table,x.current?"Projected monthly usage":"Full-month usage",UsageSummary.fmt(x.fullUsage,"m3"));
                addRow(table,"Comparable change",UsageSummary.fmt(x.change,"%"));
                addRow(table,"Tiered charge on covered usage",UsageSummary.money(x.tiered));
                addRow(table,"Estimated monthly bill (incl. minimum)",UsageSummary.money(x.fullBill));
                document.add(table);
                document.add(new Paragraph(x.projectionExplanation().replace("³","3").replace("×","x"),normal));
                document.add(new Paragraph(x.billNote(),normal));
                document.add(new Paragraph("Estimated amounts only. Not an official utility invoice. Missing data is N/A; allocation across calendar months assumes average daily consumption.",normal));
                if(Double.isFinite(x.previous)&&Double.isFinite(x.fullUsage)){
                    Map<String,Double> values=new LinkedHashMap<>();
                    values.put(x.month.minusMonths(1).toString(),x.previous);
                    values.put(x.month+(x.current?" projected":""),x.fullUsage);
                    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                    ImageIO.write(ChartGenerator.createBarChart(values).createBufferedImage(800,400),"png",bytes);
                    Image image=Image.getInstance(bytes.toByteArray());image.scaleToFit(500,260);document.add(image);
                }
            }finally{document.close();}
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
