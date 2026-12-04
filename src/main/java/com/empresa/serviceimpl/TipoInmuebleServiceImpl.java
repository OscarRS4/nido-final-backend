package com.empresa.serviceimpl;

import com.empresa.dto.TipoInmuebleActualizaDto;
import com.empresa.entity.TipoInmueble;
import com.empresa.repository.TipoInmuebleRepository;
import com.empresa.service.TipoInmuebleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TipoInmuebleServiceImpl
        implements TipoInmuebleService {

    @Autowired
    private TipoInmuebleRepository repository;

    @Override
    @Transactional
    public TipoInmueble registraTipoInmueble(
            TipoInmueble obj) {

        if (obj.getNombre() == null
                || obj.getNombre().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingrese el nombre del tipo de inmueble");
        }

        if (!"ACTIVO".equals(obj.getEstado())
                && !"INACTIVO".equals(obj.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido");
        }

        if (repository.existsByNombreIgnoreCase(
                obj.getNombre().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El tipo de inmueble ya existe");
        }

        TipoInmueble nuevo = new TipoInmueble();

        nuevo.setNombre(obj.getNombre().trim());
        nuevo.setDescripcion(obj.getDescripcion());
        nuevo.setEstado(obj.getEstado());

        return repository.save(nuevo);

    }

    @Override
    public List<TipoInmueble> listaTipoInmueble() {

        return repository.findAll();

    }

    @Override
    public List<TipoInmueble> listaActivos() {

        return repository.findByEstadoOrderByNombreAsc(
                "ACTIVO");

    }

    @Override
    public List<TipoInmueble> consultaDinamica(
            String nombre,
            String estado) {

        return repository.consultaDinamica(
                nombre, estado);

    }
    @Override
    @Transactional
    public void actualizarTipoInmueble(
            int id,
            TipoInmuebleActualizaDto dto) {

        TipoInmueble obj = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El tipo de inmueble no existe"));

        if (dto.getNombre() == null
                || dto.getNombre().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingrese el nombre del tipo de inmueble");
        }

        String nombre = dto.getNombre().trim();

        if (repository
                .existsByNombreIgnoreCaseAndIdTipoInmuebleNot(
                        nombre, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El tipo de inmueble ya existe");
        }

        obj.setNombre(nombre);

        obj.setDescripcion(
                dto.getDescripcion() == null
                        ? null
                        : dto.getDescripcion().trim());

        repository.save(obj);

    }

}