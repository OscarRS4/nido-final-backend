package com.empresa.serviceimpl;

import com.empresa.repository.ContratoRepository;
import com.empresa.repository.InmuebleRepository;
import com.empresa.repository.InquilinoRepository;
import com.empresa.repository.PagoRepository;
import com.empresa.service.DashboardService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Logger log =
            LoggerFactory.getLogger(DashboardServiceImpl.class);

    @Autowired
    private InmuebleRepository inmuebleRepository;

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private InquilinoRepository inquilinoRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Override
    public Map<String, Object> obtenerResumen() {

        log.info("Obteniendo resumen del dashboard");

        Map<String, Object> respuesta = new HashMap<>();

        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));

        LocalDateTime inicio = hoy.withDayOfMonth(1).atStartOfDay();

        LocalDateTime fin = inicio.plusMonths(1);

        // Indicadores generales
        respuesta.put("totalInmuebles",
                inmuebleRepository.count());

        respuesta.put("contratosActivos",
                contratoRepository.countByEstado("VIGENTE"));

        respuesta.put("totalInquilinos",
                inquilinoRepository.count());

        respuesta.put("ingresosMes",
                pagoRepository.totalIngresos(inicio, fin));

        // Estado de inmuebles
        respuesta.put("inmueblesDisponibles",
                inmuebleRepository.countByEstado("DISPONIBLE"));

        respuesta.put("inmueblesAlquilados",
                inmuebleRepository.countByEstado("ALQUILADO"));

        // Ingresos mensuales
        List<Object[]> resultados =
                pagoRepository.ingresosMensuales(hoy.getYear());

        List<BigDecimal> ingresosMensuales = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            ingresosMensuales.add(BigDecimal.ZERO);
        }

        for (Object[] fila : resultados) {

            int mes = ((Number) fila[0]).intValue();

            BigDecimal monto = (BigDecimal) fila[1];

            ingresosMensuales.set(mes - 1, monto);
        }

        respuesta.put("ingresosMensuales", ingresosMensuales);

        log.info("Resumen del dashboard: {}", respuesta);

        return respuesta;
    }
}