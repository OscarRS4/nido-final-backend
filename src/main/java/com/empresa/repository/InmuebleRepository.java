package com.empresa.repository;

import com.empresa.entity.Inmueble;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InmuebleRepository
        extends JpaRepository<Inmueble, Integer> {

    @Query("""
        SELECT i FROM Inmueble i
        JOIN FETCH i.propietario p
        JOIN FETCH p.ubigeo
        JOIN FETCH i.idTipoInmueble t
        JOIN FETCH i.ubigeo u
        ORDER BY i.idInmueble DESC
    """)
    List<Inmueble> listaCompleta();

    @Query("""
        SELECT i FROM Inmueble i
        JOIN FETCH i.propietario p
        JOIN FETCH p.ubigeo
        JOIN FETCH i.idTipoInmueble t
        JOIN FETCH i.ubigeo u
        WHERE (:idPropietario = -1
            OR p.idPropietario = :idPropietario)
        AND (:idTipoInmueble = -1
            OR t.idTipoInmueble = :idTipoInmueble)
        AND LOWER(u.distrito)
            LIKE LOWER(CONCAT('%', :distrito, '%'))
        AND (:estado = '' OR i.estado = :estado)
        ORDER BY i.idInmueble DESC
    """)
    List<Inmueble> consultaDinamica(
            @Param("idPropietario") Integer idPropietario,
            @Param("idTipoInmueble") Integer idTipoInmueble,
            @Param("distrito") String distrito,
            @Param("estado") String estado);

    @Query("""
        SELECT i FROM Inmueble i
        JOIN FETCH i.propietario p
        JOIN FETCH p.ubigeo
        JOIN FETCH i.idTipoInmueble
        JOIN FETCH i.ubigeo
        WHERE i.estado = 'DISPONIBLE'
        ORDER BY i.idInmueble DESC
    """)
    List<Inmueble> listaDisponibles();
    long countByEstado(String estado);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT i FROM Inmueble i
    WHERE i.idInmueble = :id
""")
    Optional<Inmueble> buscarParaContrato(
            @Param("id") Integer id);

}