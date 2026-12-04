package com.empresa.service;

import com.empresa.dto.PersonaActualizaDto;
import com.empresa.entity.Propietario;
import com.empresa.dto.PropietarioRegistroDto;

import java.util.List;

public interface PropietarioService {

    Propietario registraPropietario(
            PropietarioRegistroDto dto);

    List<Propietario> listaPropietario();

    List<Propietario> consultaDinamica(
            String nombre,
            String dni,
            String estado);
    void actualizarPropietario(
            int id,
            PersonaActualizaDto dto);

    void cambiarEstado(
            int id,
            String estado);
}