package com.TareaFinal.DesarrolloCloudNative.controller;

import com.TareaFinal.DesarrolloCloudNative.model.Curso;
import com.TareaFinal.DesarrolloCloudNative.service.CursoService;
import com.TareaFinal.DesarrolloCloudNative.service.S3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/cursos") // Ruta base del controlador[cite: 1]
@CrossOrigin(origins = "*") // Evita problemas de CORS[cite: 1]
public class CursoController {

    private final CursoService cursoService;
    private final S3Service s3Service;

    // Inyección de dependencias por constructor
    public CursoController(CursoService cursoService, S3Service s3Service) {
        this.cursoService = cursoService;
        this.s3Service = s3Service;
    }

    // 1. GET /cursos -> Obtener todos los cursos[cite: 1]
    @GetMapping
    public List<Curso> obtenerTodos() {
        return cursoService.obtenerTodos();
    }

    // 2. POST /cursos/inscribir -> Registrar un curso gatillando RabbitMQ y S3[cite: 1]
    @PostMapping("/inscribir")
    public Curso guardarCurso(@RequestBody Curso curso) {
        return cursoService.guardarCurso(curso);
    }

    // 3. GET /cursos/procesados -> Cursos que ya pasaron por la persistencia y auditoría[cite: 1]
    @GetMapping("/procesados")
    public List<Curso> obtenerProcesados() {
        return cursoService.obtenerTodos();
    }

    // 4. GET /cursos/{id} -> Obtener un curso específico mediante su ID[cite: 1]
    @GetMapping("/{id}")
    public Curso obtenerPorId(@PathVariable Long id) {
        return cursoService.obtenerPorId(id);
    }

    // 5. POST /cursos/upload -> Subir archivo adjunto directamente a AWS S3
    @PostMapping("/upload")
    public ResponseEntity<String> subirArchivo(@RequestParam("file") MultipartFile file) {
        String fileUrl = s3Service.uploadFile(file);
        return ResponseEntity.ok(fileUrl);
    }
}