package com.empresa.controller;

import com.empresa.dto.PagoRegistroDto;
import com.empresa.entity.Pago;
import com.empresa.service.PagoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/pago")

public class PagoController {

    @Autowired
    private PagoService service;

    @PostMapping
    public ResponseEntity<?> registraPago(
            @RequestBody PagoRegistroDto dto) {

        Pago pago = service.registraPago(dto);

        HashMap<String, Object> salida = new HashMap<>();

        salida.put("mensaje", "Pago registrado correctamente");
        salida.put("idPago", pago.getIdPago());

        return ResponseEntity.ok(salida);

    }

    @GetMapping
    public List<Pago> listaPago() {

        return service.listaPago();

    }

    @GetMapping("/consultaDinamica")
    public List<Pago> consultaDinamica(
            @RequestParam(defaultValue = "-1") Integer idContrato,
            @RequestParam(defaultValue = "") String metodo,
            @RequestParam(defaultValue = "") String estado) {

        return service.consultaDinamica(
                idContrato, metodo, estado);

    }
    @PatchMapping("/{id}/anular")
    public ResponseEntity<?> anularPago(
            @PathVariable Integer id) {

        service.anularPago(id);

        return ResponseEntity.ok(
                java.util.Map.of(
                        "mensaje", "Pago anulado correctamente"));
    }

}
