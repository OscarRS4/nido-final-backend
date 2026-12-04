package com.empresa.controller;

import com.empresa.dto.InquilinoRegistroDto;
import com.empresa.dto.PersonaActualizaDto;
import com.empresa.dto.UsuarioEstadoDto;
import com.empresa.entity.Inquilino;
import com.empresa.service.InquilinoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inquilino")

public class InquilinoController {

    @Autowired
    private InquilinoService service;

    @PostMapping
    public ResponseEntity<?> registro(
            @RequestBody InquilinoRegistroDto obj) {

        Inquilino objSalida =
                service.registraInquilino(obj);

        HashMap<String, Object> salida = new HashMap<>();

        salida.put("data", objSalida);

        salida.put("mensaje",
                "Registro exitoso con ID ==> "
                        + objSalida.getIdInquilino());

        return ResponseEntity.ok(salida);

    }

    @GetMapping
    public List<Inquilino> lstInquilinos() {

        return service.listaInquilinos();

    }

    @GetMapping("/consultaDinamica")
    public List<Inquilino> consultaDinamica(

            @RequestParam(defaultValue = "") String nombre,

            @RequestParam(defaultValue = "") String dni,

            @RequestParam(defaultValue = "") String estado) {

        return service.consultaDinamica(
                nombre, dni, estado);

    }
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable int id,
            @RequestBody PersonaActualizaDto dto) {

        service.actualizarInquilino(id, dto);

        return ResponseEntity.ok(Map.of(
                "mensaje",
                "Inquilino actualizado correctamente"
        ));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(
            @PathVariable int id,
            @RequestBody UsuarioEstadoDto dto) {

        service.cambiarEstado(id, dto.getEstado());

        return ResponseEntity.ok(Map.of(
                "mensaje", "Estado actualizado correctamente",
                "estado", dto.getEstado()
        ));
    }

}