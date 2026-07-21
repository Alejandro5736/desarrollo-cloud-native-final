package com.TareaFinal.DesarrolloCloudNative.service;

import com.TareaFinal.DesarrolloCloudNative.config.RabbitConfig;
import com.TareaFinal.DesarrolloCloudNative.model.Curso;
import com.TareaFinal.DesarrolloCloudNative.repository.CursoRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final S3Service s3Service;
    private final RabbitTemplate rabbitTemplate;

    public CursoService(CursoRepository cursoRepository, S3Service s3Service, RabbitTemplate rabbitTemplate) {
        this.cursoRepository = cursoRepository;
        this.s3Service = s3Service;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<Curso> obtenerTodos() {
        return cursoRepository.findAll();
    }

    /**
     * NUEVO MÉTODO: Busca un curso específico por su ID numérico en Oracle DB
     * Requerido para la ruta GET /cursos/{id}
     */
    public Curso obtenerPorId(Long id) {
        return cursoRepository.findById(id).orElse(null);
    }

    /**
     * Guarda un curso en Oracle, gatilla un evento en RabbitMQ y respalda en AWS S3.
     */
    public Curso guardarCurso(Curso curso) {
        // 1. Persistencia en Oracle Cloud ATP (A través de tu Wallet)
        Curso cursoGuardado = cursoRepository.save(curso);
        System.out.println("💾 Curso guardado con éxito en Oracle DB.");

        // 2. Mensajería Asíncrona con RabbitMQ (Desacoplamiento de la Arquitectura)
        try {
            rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_NAME, 
                RabbitConfig.ROUTING_KEY, 
                cursoGuardado
            );
            System.out.println("📦 Evento de nuevo curso publicado con éxito en RabbitMQ.");
        } catch (Exception e) {
            System.err.println("⚠️ Alerta: No se pudo enviar el mensaje a RabbitMQ: " + e.getMessage());
        }

        // 3. Almacenamiento de Objetos en AWS S3 (Bitácora de Auditoría)
        try {
            String fileName = "auditoria-curso-" + LocalDateTime.now().toLocalDate() + ".txt";
            String logContent = "=== BITÁCORA DE AUDITORÍA CLOUD NATIVE ===\n" +
                                "Fecha/Hora: " + LocalDateTime.now() + "\n" +
                                "Operación: REGISTRO_NUEVO_CURSO\n" +
                                "Datos del Objeto: " + cursoGuardado.toString() + "\n" +
                                "=========================================";

            s3Service.uploadTextFile(fileName, logContent);
            System.out.println("☁️ Respaldo de auditoría subido correctamente a Amazon S3.");
        } catch (Exception e) {
            System.err.println("⚠️ Alerta: No se pudo respaldar el log en S3: " + e.getMessage());
        }

        return cursoGuardado;
    }
}