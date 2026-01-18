package com.example.pdfconverter.converter;

import com.example.pdfconverter.exception.ConversionException;
import com.example.pdfconverter.exception.UnsupportedFileTypeException;
import com.example.pdfconverter.util.FileTypeUtils;
import com.example.pdfconverter.util.ZipUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static com.example.pdfconverter.pdf.PdfBoxHelpers.addImageAsPage;
import static com.example.pdfconverter.pdf.PdfBoxHelpers.addTextAsPages;
import static com.example.pdfconverter.pdf.PdfBoxHelpers.toBytes;

@Component
public class ZipToPdfConverter implements FileToPdfConverter {

    @Override
    public boolean supports(String extension) {
        return "zip".equals(extension);
    }

    @Override
    public byte[] convert(String filename, byte[] inputBytes) {
        try (PDDocument outDoc = new PDDocument();
             ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(inputBytes))) {

            ZipEntry entry;
            int added = 0;

            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;

                String entryName = entry.getName();
                String ext = FileTypeUtils.extension(entryName);
                byte[] entryBytes = ZipUtils.readAllBytes(zis);

                if ("txt".equals(ext)) {
                    addTextAsPages(outDoc, new String(entryBytes, StandardCharsets.UTF_8));
                    added++;
                } else if (FileTypeUtils.isImageExt(ext)) {
                    addImageAsPage(outDoc, entryBytes);
                    added++;
                } else {
                    throw new UnsupportedFileTypeException();
                }
            }

            if (added == 0) {
                throw new ConversionException(null);
            }

            return toBytes(outDoc);

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new ConversionException(e);
        }
    }
}