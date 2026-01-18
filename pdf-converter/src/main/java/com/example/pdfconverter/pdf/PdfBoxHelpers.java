package com.example.pdfconverter.pdf;

import com.example.pdfconverter.exception.UnsupportedFileTypeException;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public final class PdfBoxHelpers {
    private PdfBoxHelpers() {}

    public static byte[] toBytes(PDDocument doc) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.save(out);
        return out.toByteArray();
    }

    public static void addTextAsPages(PDDocument doc, String text) throws IOException {
        PDRectangle pageSize = PDRectangle.A4;
        float margin = 50f;
        float fontSize = 12f;
        float leading = 1.2f * fontSize;

        PDType1Font font = PDType1Font.HELVETICA;
        List<String> lines = wrapText(text, font, fontSize, pageSize.getWidth() - 2 * margin);

        PDPage page = new PDPage(pageSize);
        doc.addPage(page);

        float yStart = pageSize.getHeight() - margin;
        float y = yStart;

        PDPageContentStream cs = new PDPageContentStream(doc, page);
        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(margin, y);

        for (String line : lines) {
            if (y - leading < margin) {
                cs.endText();
                cs.close();

                page = new PDPage(pageSize);
                doc.addPage(page);

                cs = new PDPageContentStream(doc, page);
                y = yStart;

                cs.beginText();
                cs.setFont(font, fontSize);
                cs.newLineAtOffset(margin, y);
            }

            cs.showText(line);
            cs.newLineAtOffset(0, -leading);
            y -= leading;
        }

        cs.endText();
        cs.close();
    }

    public static void addImageAsPage(PDDocument doc, byte[] imageBytes) throws IOException {
        BufferedImage img = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (img == null) {
            throw new UnsupportedFileTypeException();
        }

        PDRectangle pageSize = PDRectangle.A4;
        PDPage page = new PDPage(pageSize);
        doc.addPage(page);

        PDImageXObject pdImage = PDImageXObject.createFromByteArray(doc, imageBytes, null);

        float margin = 30f;
        float maxW = pageSize.getWidth() - 2 * margin;
        float maxH = pageSize.getHeight() - 2 * margin;

        float iw = pdImage.getWidth();
        float ih = pdImage.getHeight();
        float scale = Math.min(maxW / iw, maxH / ih);

        float drawW = iw * scale;
        float drawH = ih * scale;

        float x = (pageSize.getWidth() - drawW) / 2f;
        float y = (pageSize.getHeight() - drawH) / 2f;

        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            cs.drawImage(pdImage, x, y, drawW, drawH);
        }
    }

    private static List<String> wrapText(String text, PDType1Font font, float fontSize, float maxWidth) throws IOException {
        List<String> result = new ArrayList<>();
        String[] paragraphs = text.replace("\r\n", "\n").split("\n");

        for (String p : paragraphs) {
            if (p.isEmpty()) {
                result.add("");
                continue;
            }

            String[] words = p.split("\\s+");
            StringBuilder line = new StringBuilder();

            for (String w : words) {
                String candidate = line.length() == 0 ? w : line + " " + w;
                float width = font.getStringWidth(candidate) / 1000f * fontSize;

                if (width <= maxWidth) {
                    line.setLength(0);
                    line.append(candidate);
                } else {
                    if (line.length() > 0) result.add(line.toString());
                    line.setLength(0);
                    line.append(w);
                }
            }

            if (line.length() > 0) result.add(line.toString());
        }

        return result;
    }
}