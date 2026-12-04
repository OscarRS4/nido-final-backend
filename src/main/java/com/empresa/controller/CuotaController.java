package com.empresa.controller;

import com.empresa.entity.Cuota;
import com.empresa.service.CuotaService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cuota")

public class CuotaController {

    @Autowired
    private CuotaService service;

    @GetMapping
    public List<Cuota> listaCuota() {

        return service.listaCuota();

    }

    @GetMapping("/consultaDinamica")
    public List<Cuota> consultaDinamica(
            @RequestParam(defaultValue = "-1") Integer idContrato,
            @RequestParam(defaultValue = "") String periodo,
            @RequestParam(defaultValue = "") String estado) {

        return service.consultaDinamica(
                idContrato, periodo, estado);

    }

    @GetMapping("/saldo/{idCuota}")
    public Map<String, BigDecimal> saldo(
            @PathVariable Integer idCuota) {

        return Map.of(
                "saldo", service.saldoPendiente(idCuota));

    }

}
