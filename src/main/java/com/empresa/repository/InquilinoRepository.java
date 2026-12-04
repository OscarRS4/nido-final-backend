package com.empresa.repository;

import com.empresa.entity.Inquilino;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InquilinoRepository
        extends JpaRepository<Inquilino, Integer> {

    boolean existsByDni(String dni);
    boolean existsByDniAndIdInquilinoNot(
            String dni, int idInquilino);

    @Query("""
        SELECT i FROM Inquilino i
        JOIN FETCH i.ubigeo
        ORDER BY i.idInquilino DESC
    """)
    List<Inquilino> listaCompleta();

    @Query("""
        SELECT i FROM Inquilino i
        JOIN FETCH i.ubigeo
        WHERE LOWER(CONCAT(i.nombres, ' ', i.apellidos))
            LIKE LOWER(CONCAT('%', :nombre, '%'))
        AND i.dni LIKE CONCAT('%', :dni, '%')
        AND (:estado = '' OR i.estado = :estado)
        ORDER BY i.idInquilino DESC
    """)
    List<Inquilino> consultaDinamica(
            @Param("nombre") String nombre,
            @Param("dni") String dni,
            @Param("estado") String estado
    );

}