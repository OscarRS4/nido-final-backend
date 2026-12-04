package com.empresa.repository;

import com.empresa.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface PagoRepository extends JpaRepository<Pago,Integer> {
    @Query("""
    SELECT COALESCE(SUM(p.monto), 0)
    FROM Pago p
    WHERE p.estado = 'REGISTRADO'
    AND p.fechaPago >= :inicio
    AND p.fechaPago < :fin
    """)
    BigDecimal totalIngresos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
    @Query("""
    SELECT MONTH(p.fechaPago), SUM(p.monto)
    FROM Pago p
    WHERE p.estado = 'REGISTRADO'
    AND YEAR(p.fechaPago) = :anio
    GROUP BY MONTH(p.fechaPago)
    ORDER BY MONTH(p.fechaPago)
    """)
    List<Object[]> ingresosMensuales(@Param("anio") int anio);
    @Query("""
    SELECT COALESCE(SUM(p.monto), 0)
    FROM Pago p
    WHERE p.cuota.idCuota = :idCuota
    AND p.estado = 'REGISTRADO'
    """)
    BigDecimal totalPagado(
            @Param("idCuota") Integer idCuota);

    @Query("""
    SELECT p FROM Pago p
    JOIN FETCH p.cuota c
    JOIN FETCH c.contrato co
    JOIN FETCH co.inmueble i
    JOIN FETCH i.propietario pr
    JOIN FETCH pr.ubigeo
    JOIN FETCH i.idTipoInmueble
    JOIN FETCH i.ubigeo
    JOIN FETCH co.inquilino q
    JOIN FETCH q.ubigeo
    WHERE (:idContrato = -1
           OR co.idContrato = :idContrato)
    AND (:metodo = '' OR p.metodoPago = :metodo)
    AND (:estado = '' OR p.estado = :estado)
    ORDER BY p.fechaPago DESC
    """)
    List<Pago> consultaDinamica(
            @Param("idContrato") Integer idContrato,
            @Param("metodo") String metodo,
            @Param("estado") String estado);
    @Query("""
    SELECT p.cuota.idCuota
    FROM Pago p
    WHERE p.idPago = :id
""")
    Optional<Integer> buscarIdCuota(
            @Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT p FROM Pago p
    WHERE p.idPago = :id
""")
    Optional<Pago> buscarParaAnular(
            @Param("id") Integer id);
}
