package com.empresa.service;

import com.empresa.entity.Cuota;

import java.util.List;
import java.math.BigDecimal;

public interface CuotaService {

    List<Cuota> listaCuota();

    List<Cuota> consultaDinamica(
            Integer idContrato,
            String periodo,
            String estado);

    BigDecimal saldoPendiente(Integer idCuota);

}