package com.empresa.repository;

import com.empresa.entity.Cuota;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CuotaRepository
        extends JpaRepository<Cuota, Integer> {

    boolean existsByContrato_IdContratoAndPeriodo(
            int idContrato, String periodo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Cuota c
        WHERE c.idCuota = :id
        """)
    Optional<Cuota> buscarParaPago(
            @Param("id") Integer id);

    @Query("""
        SELECT c FROM Cuota c
        JOIN FETCH c.contrato co
        JOIN FETCH co.inmueble i
        JOIN FETCH i.propietario p
        JOIN FETCH p.ubigeo
        JOIN FETCH i.idTipoInmueble
        JOIN FETCH i.ubigeo
        JOIN FETCH co.inquilino q
        JOIN FETCH q.ubigeo
        WHERE (:idContrato = -1
               OR co.idContrato = :idContrato)
        AND (:periodo = '' OR c.periodo = :periodo)
        AND (:estado = '' OR c.estado = :estado)
        ORDER BY c.fechaVencimiento DESC
        """)
    List<Cuota> consultaDinamica(
            @Param("idContrato") Integer idContrato,
            @Param("periodo") String periodo,
            @Param("estado") String estado);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT c FROM Cuota c
    WHERE c.contrato.idContrato = :idContrato
    ORDER BY c.idCuota
    """)
    List<Cuota> buscarParaRescision(
            @Param("idContrato") Integer idContrato);
    @Modifying
    @Query("""
    UPDATE Cuota c
    SET c.estado = 'VENCIDA'
    WHERE c.fechaVencimiento < :hoy
    AND c.estado IN ('PENDIENTE', 'PARCIAL')
""")
    int actualizarCuotasVencidas(
            @Param("hoy") LocalDate hoy);


}