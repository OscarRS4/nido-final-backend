package com.empresa.repository;

import com.empresa.entity.TipoInmueble;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TipoInmuebleRepository
        extends JpaRepository<TipoInmueble, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);

    List<TipoInmueble> findByEstadoOrderByNombreAsc(String estado);

    @Query("""
        SELECT t FROM TipoInmueble t
        WHERE LOWER(t.nombre)
            LIKE LOWER(CONCAT('%', :nombre, '%'))
        AND (:estado = '' OR t.estado = :estado)
        ORDER BY t.idTipoInmueble DESC
    """)
    List<TipoInmueble> consultaDinamica(
            @Param("nombre") String nombre,
            @Param("estado") String estado);
    boolean existsByNombreIgnoreCaseAndIdTipoInmuebleNot(
            String nombre,
            int idTipoInmueble);

}