package com.empresa.repository;

import com.empresa.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    Optional<Rol> findByNombre(String nombre);

    List<Rol> findByEstado(String estado);
    List<Rol> findByEstadoAndNombreIn(
            String estado,
            List<String> nombres);
}