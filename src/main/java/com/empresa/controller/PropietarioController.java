package com.empresa.controller;

import com.empresa.dto.PersonaActualizaDto;
import com.empresa.dto.PropietarioRegistroDto;
import com.empresa.dto.UsuarioEstadoDto;
import com.empresa.entity.Propietario;
import com.empresa.service.PropietarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/propietario")

public class PropietarioController {

    @Autowired
    private PropietarioService service;

    @PostMapping
    public ResponseEntity<?> registro(
            @RequestBody PropietarioRegistroDto dto) {

        Propietario objSalida =
                service.registraPropietario(dto);

        HashMap<String, Object> salida = new HashMap<>();

        salida.put("data", objSalida);

        salida.put("mensaje",
                "Registro exitoso con ID ==> "
                        + objSalida.getIdPropietario());

        return ResponseEntity.ok(salida);
    }

    @GetMapping
    public List<Propietario> lstPropietarios() {

        return service.listaPropietario();
    }

    @GetMapping("/consultaDinamica")
    public List<Propietario> consultaDinamica(

            @RequestParam(defaultValue = "")
            String nombre,

            @RequestParam(defaultValue = "")
            String dni,

            @RequestParam(defaultValue = "")
            String estado) {

        return service.consultaDinamica(
                nombre,
                dni,
                estado);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable int id,
            @RequestBody PersonaActualizaDto dto) {

        service.actualizarPropietario(id, dto);

        return ResponseEntity.ok(Map.of(
                "mensaje",
                "Propietario actualizado correctamente"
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