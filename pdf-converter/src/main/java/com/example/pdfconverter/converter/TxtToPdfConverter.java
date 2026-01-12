package com.example.pdfconverter.converter;

import com.example.pdfconverter.exception.ConversionException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

import static com.example.pdfconverter.pdf.PdfBoxHelpers.addTextAsPages;
import static com.example.pdfconverter.pdf.PdfBoxHelpers.toBytes;

@Component
public class TxtToPdfConverter implements FileToPdfConverter {

    @Override
    public boolean supports(String extension) {
        return "txt".equals(extension);
    }

    @Override
    public byte[] convert(String filename, byte[] inputBytes) {
        try (PDDocument doc = new PDDocument()) {
            addTextAsPages(doc, new String(inputBytes, StandardCharsets.UTF_8));
            return toBytes(doc);
        } catch (Exception e) {
            throw new ConversionException(e);
        }
    }
}