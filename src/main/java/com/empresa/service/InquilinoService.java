package com.empresa.service;

import com.empresa.dto.InquilinoRegistroDto;
import com.empresa.dto.PersonaActualizaDto;
import com.empresa.entity.Inquilino;

import java.util.List;

public interface InquilinoService {

    public abstract Inquilino registraInquilino(
            InquilinoRegistroDto dto);

    public abstract List<Inquilino> listaInquilinos();

    public abstract List<Inquilino> consultaDinamica(
            String nombre,
            String dni,
            String estado);
    void actualizarInquilino(
            int id,
            PersonaActualizaDto dto);

    void cambiarEstado(
            int id,
            String estado);

}