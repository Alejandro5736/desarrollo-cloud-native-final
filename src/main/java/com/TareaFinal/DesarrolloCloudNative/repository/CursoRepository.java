package com.TareaFinal.DesarrolloCloudNative.repository;

import com.TareaFinal.DesarrolloCloudNative.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {
    // Gracias a JpaRepository, ya tienes listos métodos como:
    // save(), findById(), findAll(), deleteById(), etc.
}