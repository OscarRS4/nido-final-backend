package com.empresa.service;

import com.empresa.dto.ContratoRegistroDto;
import com.empresa.entity.Contrato;

import java.util.List;

public interface ContratoService {

    Contrato registraContrato(ContratoRegistroDto dto);

    List<Contrato> listaContrato();

    List<Contrato> consultaDinamica(
            Integer idInmueble,
            Integer idInquilino,
            String estado);
    void finalizarContrato(int id);

    void rescindirContrato(int id);

}