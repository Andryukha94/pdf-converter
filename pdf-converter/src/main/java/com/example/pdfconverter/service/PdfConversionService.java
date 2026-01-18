package com.example.pdfconverter.service;

import com.example.pdfconverter.exception.UnsupportedFileTypeException;
import com.example.pdfconverter.converter.FileToPdfConverter;
import com.example.pdfconverter.util.FileTypeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfConversionService {

    private final List<FileToPdfConverter> converters;

    public byte[] convertToPdf(String originalKey, byte[] inputBytes) {
        String ext = FileTypeUtils.extension(originalKey);

        FileToPdfConverter converter = converters.stream()
                .filter(c -> c.supports(ext))
                .findFirst()
                .orElseThrow(UnsupportedFileTypeException::new);

        return converter.convert(originalKey, inputBytes);
    }
}