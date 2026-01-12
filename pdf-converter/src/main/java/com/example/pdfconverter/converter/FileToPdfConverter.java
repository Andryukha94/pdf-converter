package com.example.pdfconverter.converter;

public interface FileToPdfConverter {
    boolean supports(String extension);
    byte[] convert(String filename, byte[] inputBytes);
}
