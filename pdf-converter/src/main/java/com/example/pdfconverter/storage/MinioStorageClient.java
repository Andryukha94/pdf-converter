package com.example.pdfconverter.storage;

import com.example.pdfconverter.exception.MinioUnavailableException;
import com.example.pdfconverter.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class MinioStorageClient implements StorageService {

    private final S3Client s3;

    @Override
    public byte[] download(String bucket, String objectKey) {
        try {
            ResponseBytes<GetObjectResponse> bytes =
                    s3.getObjectAsBytes(GetObjectRequest.builder().bucket(bucket).key(objectKey).build());
            return bytes.asByteArray();
        } catch (S3Exception e) {
            if (e.statusCode() == HttpStatus.NOT_FOUND.value()) {
                throw new NotFoundException(e);
            }
            throw new MinioUnavailableException(e);
        }
    }

    @Override
    public void upload(String bucket, String objectKey, byte[] data, String contentType) {
        s3.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(objectKey)
                        .contentType(contentType)
                        .build(),
                RequestBody.fromBytes(data)
        );
    }

    @Override
    public boolean exists(String bucket, String objectKey) {
        try {
            s3.headObject(HeadObjectRequest.builder().bucket(bucket).key(objectKey).build());
            return true;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) return false;
            throw e;
        }
    }
}
