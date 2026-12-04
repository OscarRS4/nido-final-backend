package com.empresa.repository;

import com.empresa.entity.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;
import java.util.List;

public interface ContratoRepository
        extends JpaRepository<Contrato, Integer> {

    long countByEstado(String estado);
    boolean existsByInmueble_IdInmueble(int idInmueble);
    boolean existsByInquilino_IdInquilinoAndEstado(
            int idInquilino,
            String estado);

    boolean existsByInmueble_Propietario_IdPropietarioAndEstado(
            int idPropietario,
            String estado);

    boolean existsByInmueble_IdInmuebleAndEstado(
            int idInmueble, String estado);

    @Query("""
        SELECT c FROM Contrato c
        JOIN FETCH c.inmueble i
        JOIN FETCH i.propietario p
        JOIN FETCH p.ubigeo
        JOIN FETCH i.idTipoInmueble
        JOIN FETCH i.ubigeo
        JOIN FETCH c.inquilino q
        JOIN FETCH q.ubigeo
        WHERE (:idInmueble = -1
               OR i.idInmueble = :idInmueble)
        AND (:idInquilino = -1
               OR q.idInquilino = :idInquilino)
        AND (:estado = '' OR c.estado = :estado)
        ORDER BY c.idContrato DESC
        """)
    List<Contrato> consultaDinamica(
            @Param("idInmueble") Integer idInmueble,
            @Param("idInquilino") Integer idInquilino,
            @Param("estado") String estado);
    @Query("""
    SELECT c.inmueble.idInmueble
    FROM Contrato c
    WHERE c.idContrato = :id
    """)
    Optional<Integer> buscarIdInmueble(
            @Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT c FROM Contrato c
    WHERE c.idContrato = :id
    """)
    Optional<Contrato> buscarParaCerrar(
            @Param("id") Integer id);

    boolean existsByInmueble_IdInmuebleAndEstadoAndIdContratoNot(
            int idInmueble,
            String estado,
            int idContrato);

}