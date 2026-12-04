package com.empresa.serviceimpl;

import com.empresa.dto.InmuebleRegistroDto;
import com.empresa.entity.*;
import com.empresa.repository.*;
import com.empresa.service.InmuebleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InmuebleServiceImpl implements InmuebleService {

    @Autowired
    private InmuebleRepository repository;

    @Autowired
    private PropietarioRepository propietarioRepository;

    @Autowired
    private TipoInmuebleRepository tipoInmuebleRepository;

    @Autowired
    private UbigeoRepository ubigeoRepository;

    @Autowired
    private ContratoRepository contratoRepository;

    @Override
    @Transactional
    public Inmueble registraInmueble(InmuebleRegistroDto dto) {

        // VALIDAR CAMPOS OBLIGATORIOS

        if (dto.getIdPropietario() == null
                || dto.getIdTipoInmueble() == null
                || dto.getIdUbigeo() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seleccione propietario, tipo de inmueble y ubigeo");
        }

        if (dto.getDireccion() == null
                || dto.getDireccion().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingrese la dirección del inmueble");
        }

        // VALIDAR PRECIO

        if (dto.getPrecio() == null
                || dto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio debe ser mayor a cero");
        }

        // VALIDAR AREA

        if (dto.getArea() != null
                && dto.getArea().compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El área debe ser mayor a cero");
        }

        // VALIDAR HABITACIONES

        if (dto.getHabitaciones() == null
                || dto.getHabitaciones() < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingrese una cantidad válida de habitaciones");
        }

        // BUSCAR PROPIETARIO

        Propietario propietario = propietarioRepository
                .findById(dto.getIdPropietario())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El propietario no existe"));

        if (!"ACTIVO".equals(propietario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El propietario se encuentra inactivo");
        }

        // BUSCAR TIPO DE INMUEBLE

        TipoInmueble tipo = tipoInmuebleRepository
                .findById(dto.getIdTipoInmueble())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El tipo de inmueble no existe"));

        if (!"ACTIVO".equals(tipo.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de inmueble se encuentra inactivo");
        }

        // BUSCAR UBIGEO

        Ubigeo ubigeo = ubigeoRepository
                .findById(dto.getIdUbigeo())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El ubigeo no existe"));

        // REGISTRAR INMUEBLE

        Inmueble inmueble = new Inmueble();

        inmueble.setPropietario(propietario);
        inmueble.setIdTipoInmueble(tipo);
        inmueble.setUbigeo(ubigeo);

        inmueble.setDireccion(dto.getDireccion().trim());
        inmueble.setDescripcion(dto.getDescripcion());
        inmueble.setArea(dto.getArea());
        inmueble.setHabitaciones(dto.getHabitaciones());
        inmueble.setPrecio(dto.getPrecio());

        inmueble.setEstado("DISPONIBLE");

        // Inicializar el ubigeo del propietario para la respuesta JSON
        if (propietario.getUbigeo() != null) {
            propietario.getUbigeo().getDistrito();
        }

        return repository.save(inmueble);

    }

    @Override
    @Transactional(readOnly = true)
    public List<Inmueble> listaInmueble() {

        return repository.listaCompleta();

    }

    @Override
    @Transactional(readOnly = true)
    public List<Inmueble> listaDisponibles() {

        return repository.listaDisponibles();

    }

    @Override
    @Transactional(readOnly = true)
    public List<Inmueble> consultaDinamica(
            Integer idPropietario,
            Integer idTipoInmueble,
            String distrito,
            String estado) {

        return repository.consultaDinamica(
                idPropietario,
                idTipoInmueble,
                distrito,
                estado);

    }
    @Override
    @Transactional
    public void actualizarInmueble(
            int id,
            InmuebleRegistroDto dto) {

        Inmueble inmueble = repository.buscarParaContrato(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El inmueble no existe"));

        // VALIDAR CAMPOS OBLIGATORIOS

        if (dto.getIdPropietario() == null
                || dto.getIdTipoInmueble() == null
                || dto.getIdUbigeo() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seleccione propietario, tipo de inmueble y ubigeo");
        }

        if (dto.getDireccion() == null
                || dto.getDireccion().isBlank()
                || dto.getDireccion().trim().length() > 250) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingrese una dirección válida");
        }

        if (dto.getDescripcion() != null
                && dto.getDescripcion().length() > 500) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La descripción supera los 500 caracteres");
        }

        // VALIDAR PRECIO

        if (dto.getPrecio() == null
                || dto.getPrecio().compareTo(
                new BigDecimal("0.01")) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio debe ser mayor a cero");
        }

        // VALIDAR AREA

        if (dto.getArea() != null
                && dto.getArea().compareTo(
                new BigDecimal("0.01")) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El área debe ser mayor a cero");
        }

        // VALIDAR HABITACIONES

        if (dto.getHabitaciones() == null
                || dto.getHabitaciones() < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingrese una cantidad válida de habitaciones");
        }

        // VALIDAR HISTORIAL DE CONTRATOS

        boolean cambiaPropietario =
                inmueble.getPropietario().getIdPropietario()
                        != dto.getIdPropietario();

        if (cambiaPropietario
                && contratoRepository
                .existsByInmueble_IdInmueble(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede cambiar el propietario porque "
                            + "el inmueble tiene historial de contratos");
        }

        // BUSCAR PROPIETARIO

        Propietario propietario = propietarioRepository
                .findById(dto.getIdPropietario())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El propietario no existe"));

        if (cambiaPropietario
                && !"ACTIVO".equals(propietario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El propietario se encuentra inactivo");
        }

        // BUSCAR TIPO DE INMUEBLE

        TipoInmueble tipo = tipoInmuebleRepository
                .findById(dto.getIdTipoInmueble())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El tipo de inmueble no existe"));

        boolean cambiaTipo =
                inmueble.getIdTipoInmueble().getIdTipoInmueble()
                        != dto.getIdTipoInmueble();

        if (cambiaTipo && !"ACTIVO".equals(tipo.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El tipo de inmueble se encuentra inactivo");
        }

        // BUSCAR UBIGEO

        Ubigeo ubigeo = ubigeoRepository
                .findById(dto.getIdUbigeo())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El ubigeo no existe"));

        // ACTUALIZAR INMUEBLE

        inmueble.setPropietario(propietario);
        inmueble.setIdTipoInmueble(tipo);
        inmueble.setUbigeo(ubigeo);

        inmueble.setDireccion(dto.getDireccion().trim());
        inmueble.setDescripcion(dto.getDescripcion());
        inmueble.setArea(dto.getArea());
        inmueble.setHabitaciones(dto.getHabitaciones());
        inmueble.setPrecio(dto.getPrecio());

        repository.save(inmueble);

    }
    @Override
    @Transactional
    public void cambiarEstado(int id, String estado) {

        if (!"DISPONIBLE".equals(estado)
                && !"INACTIVO".equals(estado)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido");
        }

        Inmueble inmueble = repository.buscarParaContrato(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El inmueble no existe"));

        // VALIDAR CONTRATOS VIGENTES

        boolean tieneContratoVigente =
                contratoRepository
                        .existsByInmueble_IdInmuebleAndEstado(
                                id, "VIGENTE");

        if ("ALQUILADO".equals(inmueble.getEstado())
                || tieneContratoVigente) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El inmueble tiene un contrato vigente "
                            + "o figura como alquilado");
        }

        // VALIDAR REACTIVACION

        if ("DISPONIBLE".equals(estado)) {

            if (!"ACTIVO".equals(
                    inmueble.getPropietario().getEstado())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El propietario se encuentra inactivo");
            }

            if (!"ACTIVO".equals(
                    inmueble.getIdTipoInmueble().getEstado())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El tipo de inmueble se encuentra inactivo");
            }

        }

        inmueble.setEstado(estado);

        repository.save(inmueble);

    }

}