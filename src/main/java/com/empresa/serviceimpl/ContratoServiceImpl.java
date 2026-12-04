package com.empresa.serviceimpl;

import com.empresa.dto.ContratoRegistroDto;
import com.empresa.entity.*;
import com.empresa.repository.*;
import com.empresa.service.ContratoService;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Isolation;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class ContratoServiceImpl implements ContratoService {

    @Autowired
    private ContratoRepository repository;

    @Autowired
    private InmuebleRepository inmuebleRepository;

    @Autowired
    private InquilinoRepository inquilinoRepository;


    @Autowired
    private CuotaRepository cuotaRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Override
    @Transactional
    public Contrato registraContrato(ContratoRegistroDto dto) {

        if (dto.getIdInmueble() == null ||
                dto.getIdInquilino() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seleccione inmueble e inquilino");
        }

        if (dto.getFechaInicio() == null ||
                dto.getFechafinal() == null ||
                !dto.getFechafinal().isAfter(dto.getFechaInicio())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las fechas del contrato no son válidas");
        }

        if (dto.getMonto() == null ||
                dto.getMonto().signum() <= 0 ||
                dto.getMonto().stripTrailingZeros().scale() > 2 ||
                dto.getMonto().compareTo(
                        new java.math.BigDecimal("99999999.99")) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El monto mensual no es válido");
        }

        Inmueble inmueble = inmuebleRepository
                .buscarParaContrato(dto.getIdInmueble())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inmueble no encontrado"));

        if (!"DISPONIBLE".equals(inmueble.getEstado()) ||
                repository.existsByInmueble_IdInmuebleAndEstado(
                        inmueble.getIdInmueble(), "VIGENTE")) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El inmueble no está disponible");
        }
        if (!"ACTIVO".equals(
                inmueble.getPropietario().getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El propietario no se encuentra activo");
        }

        if (!"ACTIVO".equals(
                inmueble.getIdTipoInmueble().getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El tipo de inmueble no se encuentra activo");
        }

        Inquilino inquilino = inquilinoRepository
                .findById(dto.getIdInquilino())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inquilino no encontrado"));

        if (!"ACTIVO".equals(inquilino.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El inquilino no está activo");
        }

        // Contratos por meses completos.
        long meses = java.time.temporal.ChronoUnit.MONTHS.between(
                YearMonth.from(dto.getFechaInicio()),
                YearMonth.from(dto.getFechafinal()));

        if (meses < 1 || meses > 120 ||
                !dto.getFechaInicio().plusMonths(meses)
                        .equals(dto.getFechafinal())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El contrato debe durar entre 1 y 120 meses completos");
        }

        Contrato contrato = new Contrato();

        contrato.setInmueble(inmueble);
        contrato.setInquilino(inquilino);
        contrato.setFechaInicio(dto.getFechaInicio());
        contrato.setFechafinal(dto.getFechafinal());
        contrato.setMonto(dto.getMonto());
        contrato.setEstado("VIGENTE");

        contrato = repository.save(contrato);

        // Generación automática de cuotas.

        for (int n = 0; n < meses; n++) {

            LocalDate fecha = dto.getFechaInicio().plusMonths(n);

            Cuota cuota = new Cuota();

            cuota.setContrato(contrato);
            cuota.setPeriodo(YearMonth.from(fecha).toString());
            cuota.setFechaVencimiento(fecha);
            cuota.setMonto(contrato.getMonto());
            cuota.setEstado("PENDIENTE");

            cuotaRepository.save(cuota);

        }

        inmueble.setEstado("ALQUILADO");

        inmuebleRepository.save(inmueble);

        return contrato;

    }

    @Override
    public List<Contrato> listaContrato() {

        return repository.consultaDinamica(-1, -1, "");

    }

    @Override
    public List<Contrato> consultaDinamica(
            Integer idInmueble,
            Integer idInquilino,
            String estado) {

        return repository.consultaDinamica(
                idInmueble, idInquilino, estado);

    }
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void finalizarContrato(int id) {

        cerrarContrato(id, false);

    }
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void rescindirContrato(int id) {

        cerrarContrato(id, true);

    }
    private void cerrarContrato(
            int id,
            boolean rescindir) {

        Integer idInmueble = repository
                .buscarIdInmueble(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El contrato no existe"));

        Inmueble inmueble = inmuebleRepository
                .buscarParaContrato(idInmueble)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El inmueble no existe"));

        Contrato contrato = repository
                .buscarParaCerrar(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El contrato no existe"));

        // VALIDAR ESTADO DEL CONTRATO

        if (!"VIGENTE".equals(contrato.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El contrato ya no se encuentra vigente");
        }

        LocalDate hoy = LocalDate.now(
                ZoneId.of("America/Lima"));

        // VALIDAR FINALIZACION

        if (!rescindir
                && hoy.isBefore(contrato.getFechafinal())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El contrato todavía no ha llegado "
                            + "a su fecha de finalización");
        }

        // VALIDAR RESCISION

        if (rescindir
                && !hoy.isBefore(contrato.getFechafinal())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El contrato debe finalizarse, "
                            + "no rescindirse");
        }

        // CANCELAR CUOTAS FUTURAS

        if (rescindir) {

            List<Cuota> cuotas =
                    cuotaRepository.buscarParaRescision(id);

            for (Cuota cuota : cuotas) {

                if (cuota.getFechaVencimiento()
                        .isAfter(hoy)) {

                    if (pagoRepository.totalPagado(
                            cuota.getIdCuota()).signum() > 0) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Existen pagos adelantados. "
                                        + "Debe regularizarlos antes "
                                        + "de rescindir el contrato");
                    }

                    cuota.setEstado("CANCELADA");

                    cuotaRepository.save(cuota);

                }

            }

        }

        // ACTUALIZAR CONTRATO

        contrato.setEstado(
                rescindir ? "RESCINDIDO" : "FINALIZADO");

        repository.saveAndFlush(contrato);

        // VERIFICAR OTROS CONTRATOS VIGENTES

        boolean tieneOtroContrato =
                repository
                        .existsByInmueble_IdInmuebleAndEstadoAndIdContratoNot(
                                idInmueble,
                                "VIGENTE",
                                id);

        // LIBERAR INMUEBLE

        if (!tieneOtroContrato
                && "ALQUILADO".equals(inmueble.getEstado())) {

            inmueble.setEstado("DISPONIBLE");

            inmuebleRepository.save(inmueble);

        }

    }

}