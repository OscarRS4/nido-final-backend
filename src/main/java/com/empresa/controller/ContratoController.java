package com.empresa.controller;

import com.empresa.dto.ContratoRegistroDto;
import com.empresa.entity.Contrato;
import com.empresa.service.ContratoService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/contrato")

public class ContratoController {

    @Autowired
    private ContratoService service;

    @PostMapping
    public ResponseEntity<?> registraContrato(
            @RequestBody ContratoRegistroDto dto) {

        Contrato contrato = service.registraContrato(dto);

        HashMap<String, Object> salida = new HashMap<>();

        salida.put("mensaje", "Contrato registrado correctamente");
        salida.put("idContrato", contrato.getIdContrato());

        return ResponseEntity.ok(salida);

    }

    @GetMapping
    public List<Contrato> listaContrato() {

        return service.listaContrato();

    }

    @GetMapping("/consultaDinamica")
    public List<Contrato> consultaDinamica(
            @RequestParam(defaultValue = "-1") Integer idInmueble,
            @RequestParam(defaultValue = "-1") Integer idInquilino,
            @RequestParam(defaultValue = "") String estado) {

        return service.consultaDinamica(
                idInmueble, idInquilino, estado);

    }
    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<?> finalizarContrato(
            @PathVariable int id) {

        service.finalizarContrato(id);

        return ResponseEntity.ok(Map.of(
                "mensaje",
                "Contrato finalizado correctamente"
        ));

    }

    @PatchMapping("/{id}/rescindir")
    public ResponseEntity<?> rescindirContrato(
            @PathVariable int id) {

        service.rescindirContrato(id);

        return ResponseEntity.ok(Map.of(
                "mensaje",
                "Contrato rescindido correctamente"
        ));

    }

}
