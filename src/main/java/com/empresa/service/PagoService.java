package com.empresa.service;

import com.empresa.dto.PagoRegistroDto;
import com.empresa.entity.Pago;

import java.util.List;

public interface PagoService {

    Pago registraPago(PagoRegistroDto dto);

    List<Pago> listaPago();
    void anularPago(Integer idPago);

    List<Pago> consultaDinamica(
            Integer idContrato,
            String metodo,
            String estado);

}