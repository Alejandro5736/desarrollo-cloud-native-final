package com.TareaFinal.DesarrolloCloudNative.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    // Inyección de dependencias por constructor
    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * Método 1: Subida de texto/JSON directamente
     */
    public String uploadTextFile(String fileName, String content) {
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .contentType("application/json")
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromString(content, StandardCharsets.UTF_8));
            return "Archivo '" + fileName + "' subido exitosamente a Amazon S3.";
        } catch (Exception e) {
            throw new RuntimeException("Error crítico al subir archivo a S3: " + e.getMessage(), e);
        }
    }

    /**
     * Método 2: Subida de archivos físicos (PDFs, Imágenes, .txt, etc.)
     */
    public String uploadFile(MultipartFile file) {
        try {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Error al leer los bytes del archivo: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error crítico al subir archivo a S3: " + e.getMessage(), e);
        }
    }
}