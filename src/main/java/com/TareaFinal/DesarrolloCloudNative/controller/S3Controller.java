package com.TareaFinal.DesarrolloCloudNative.controller;

import com.TareaFinal.DesarrolloCloudNative.service.S3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/s3")
public class S3Controller {

    private final S3Service s3Service;

    public S3Controller(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    // Endpoint 1: Subida de archivos físicos (Imágenes, PDF, etc.)
    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        String fileName = s3Service.uploadFile(file);
        Map<String, String> response = new HashMap<>();
        response.put("mensaje", "Archivo subido exitosamente a Amazon S3");
        response.put("nombreArchivo", fileName);
        return ResponseEntity.ok(response);
    }

    // Endpoint 2: Subida de JSON/Texto directamente
    @PostMapping("/upload-text")
    public ResponseEntity<Map<String, String>> uploadText(@RequestParam String fileName, @RequestBody String content) {
        String resultado = s3Service.uploadTextFile(fileName, content);
        Map<String, String> response = new HashMap<>();
        response.put("mensaje", resultado);
        return ResponseEntity.ok(response);
    }
}