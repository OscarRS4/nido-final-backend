package com.empresa.serviceimpl;

import com.empresa.dto.PagoRegistroDto;
import com.empresa.entity.Cuota;
import com.empresa.entity.Pago;
import com.empresa.repository.CuotaRepository;
import com.empresa.repository.PagoRepository;
import com.empresa.service.PagoService;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PagoServiceImpl implements PagoService {

    @Autowired
    private PagoRepository repository;

    @Autowired
    private CuotaRepository cuotaRepository;

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Pago registraPago(PagoRegistroDto dto) {

        if (dto.getIdCuota() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seleccione una cuota");
        }

        if (dto.getMonto() == null ||
                dto.getMonto().signum() <= 0 ||
                dto.getMonto().stripTrailingZeros().scale() > 2 ||
                dto.getMonto().compareTo(
                        new BigDecimal("99999999.99")) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El monto del pago no es válido");
        }

        if (dto.getMetodoPago() == null ||
                dto.getMetodoPago().isBlank() ||
                dto.getMetodoPago().trim().length() > 30) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingrese un método de pago válido");
        }

        Cuota cuota = cuotaRepository
                .buscarParaPago(dto.getIdCuota())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuota no encontrada"));
        if ("CANCELADA".equals(cuota.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede registrar un pago "
                            + "sobre una cuota cancelada");
        }

        BigDecimal pagado = repository.totalPagado(
                cuota.getIdCuota());

        BigDecimal saldo = cuota.getMonto().subtract(pagado);

        if (saldo.signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La cuota ya está pagada");
        }

        if (dto.getMonto().compareTo(saldo) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pago supera el saldo pendiente");
        }

        Pago pago = new Pago();

        pago.setCuota(cuota);
        pago.setMonto(dto.getMonto());
        pago.setMetodoPago(dto.getMetodoPago()
                .trim().toUpperCase(java.util.Locale.ROOT));
        pago.setFechaPago(
                LocalDateTime.now(ZoneId.of("America/Lima")));
        pago.setEstado("REGISTRADO");

        pago = repository.save(pago);

        actualizarEstadoCuota(
                cuota, pagado.add(dto.getMonto()));

        return pago;

    }

    @Override
    public List<Pago> listaPago() {

        return repository.consultaDinamica(-1, "", "");

    }

    @Override
    public List<Pago> consultaDinamica(
            Integer idContrato,
            String metodo,
            String estado) {

        return repository.consultaDinamica(
                idContrato, metodo, estado);

    }
    private void actualizarEstadoCuota(
            Cuota cuota, BigDecimal pagado) {

        LocalDate hoy = LocalDate.now(
                ZoneId.of("America/Lima"));

        if ("CANCELADA".equals(cuota.getEstado())) {
            return;
        }

        if (pagado.compareTo(cuota.getMonto()) >= 0) {

            cuota.setEstado("PAGADA");

        } else if (cuota.getFechaVencimiento().isBefore(hoy)) {

            cuota.setEstado("VENCIDA");

        } else if (pagado.signum() > 0) {

            cuota.setEstado("PARCIAL");

        } else {

            cuota.setEstado("PENDIENTE");
        }

        cuotaRepository.save(cuota);
    }
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void anularPago(Integer idPago) {

        Integer idCuota = repository.buscarIdCuota(idPago)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pago no encontrado"));

        Cuota cuota = cuotaRepository.buscarParaPago(idCuota)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuota no encontrada"));

        Pago pago = repository.buscarParaAnular(idPago)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pago no encontrado"));

        if (!"REGISTRADO".equals(pago.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pago ya se encuentra anulado");
        }

        pago.setEstado("ANULADO");

        repository.saveAndFlush(pago);

        BigDecimal pagado = repository.totalPagado(idCuota);

        actualizarEstadoCuota(cuota, pagado);
    }

}