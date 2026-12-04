package com.empresa.serviceimpl;

import com.empresa.entity.Cuota;
import com.empresa.repository.CuotaRepository;
import com.empresa.repository.PagoRepository;
import com.empresa.service.CuotaService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class CuotaServiceImpl implements CuotaService {

    @Autowired
    private CuotaRepository repository;

    @Autowired
    private PagoRepository pagoRepository;

    private void actualizarVencimientos() {

        repository.actualizarCuotasVencidas(
                LocalDate.now(ZoneId.of("America/Lima")));
    }

    @Override
    @Transactional
    public List<Cuota> listaCuota() {

        actualizarVencimientos();

        return repository.consultaDinamica(-1, "", "");
    }

    @Override
    @Transactional
    public List<Cuota> consultaDinamica(
            Integer idContrato,
            String periodo,
            String estado) {

        actualizarVencimientos();

        return repository.consultaDinamica(
                idContrato, periodo, estado);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal saldoPendiente(Integer idCuota) {

        Cuota cuota = repository.findById(idCuota)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuota no encontrada"));

        if ("CANCELADA".equals(cuota.getEstado())) {

            return BigDecimal.ZERO;
        }

        BigDecimal pagado = pagoRepository.totalPagado(idCuota);

        return cuota.getMonto()
                .subtract(pagado)
                .max(BigDecimal.ZERO);
    }
}