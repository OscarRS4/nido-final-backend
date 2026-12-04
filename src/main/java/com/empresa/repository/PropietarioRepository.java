package com.empresa.repository;

import com.empresa.entity.Propietario;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PropietarioRepository
        extends JpaRepository<Propietario, Integer> {

    boolean existsByDni(String dni);
    boolean existsByDniAndIdPropietarioNot(
            String dni, int idPropietario);

    @Query("""
        SELECT p FROM Propietario p
        JOIN FETCH p.ubigeo
        WHERE LOWER(CONCAT(p.nombres, ' ', p.apellidos))
            LIKE LOWER(CONCAT('%', :nombre, '%'))
        AND p.dni LIKE CONCAT('%', :dni, '%')
        AND (:estado = '' OR p.estado = :estado)
        ORDER BY p.idPropietario DESC
        """)
    List<Propietario> consultaDinamica(
            @Param("nombre") String nombre,
            @Param("dni") String dni,
            @Param("estado") String estado);

    @Query("SELECT p FROM Propietario p JOIN FETCH p.ubigeo")
    List<Propietario> listaCompleta();
}