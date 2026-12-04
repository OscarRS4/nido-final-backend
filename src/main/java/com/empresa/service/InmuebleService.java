package com.empresa.service;

import com.empresa.dto.InmuebleRegistroDto;
import com.empresa.entity.Inmueble;

import java.util.List;

public interface InmuebleService {

    public abstract Inmueble registraInmueble(
            InmuebleRegistroDto dto);

    public abstract List<Inmueble> listaInmueble();

    public abstract List<Inmueble> listaDisponibles();

    public abstract List<Inmueble> consultaDinamica(
            Integer idPropietario,
            Integer idTipoInmueble,
            String distrito,
            String estado);
    public abstract void actualizarInmueble(
            int id,
            InmuebleRegistroDto dto);

    public abstract void cambiarEstado(
            int id,
            String estado);

}