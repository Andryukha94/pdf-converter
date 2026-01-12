package com.example.pdfconverter.converter;

import com.example.pdfconverter.exception.ConversionException;
import com.example.pdfconverter.util.FileTypeUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;

import static com.example.pdfconverter.pdf.PdfBoxHelpers.addImageAsPage;
import static com.example.pdfconverter.pdf.PdfBoxHelpers.toBytes;

@Component
public class ImageToPdfConverter implements FileToPdfConverter {

    @Override
    public boolean supports(String extension) {
        return FileTypeUtils.isImageExt(extension);
    }

    @Override
    public byte[] convert(String filename, byte[] inputBytes) {
        try (PDDocument doc = new PDDocument()) {
            addImageAsPage(doc, inputBytes);
            return toBytes(doc);
        } catch (Exception e) {
            throw new ConversionException(e);
        }
    }
}
