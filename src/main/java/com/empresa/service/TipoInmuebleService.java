package com.empresa.service;

import com.empresa.dto.TipoInmuebleActualizaDto;
import com.empresa.entity.TipoInmueble;

import java.util.List;

public interface TipoInmuebleService {

    public abstract TipoInmueble registraTipoInmueble(
            TipoInmueble obj);

    public abstract List<TipoInmueble> listaTipoInmueble();

    public abstract List<TipoInmueble> listaActivos();

    public abstract List<TipoInmueble> consultaDinamica(
            String nombre,
            String estado);
    public abstract void actualizarTipoInmueble(
            int id,
            TipoInmuebleActualizaDto dto);

}