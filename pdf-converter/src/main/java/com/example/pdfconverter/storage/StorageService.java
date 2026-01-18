package com.example.pdfconverter.storage;

public interface StorageService {
    byte[] download(String bucket, String objectKey);
    void upload(String bucket, String objectKey, byte[] data, String contentType);
    boolean exists(String bucket, String objectKey);
}
