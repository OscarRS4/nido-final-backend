package com.empresa.controller;

import com.empresa.dto.InmuebleRegistroDto;
import com.empresa.entity.Inmueble;
import com.empresa.service.InmuebleService;
import com.empresa.dto.UsuarioEstadoDto;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/inmueble")

public class InmuebleController {

    @Autowired
    private InmuebleService service;

    @PostMapping
    public ResponseEntity<?> registra(
            @RequestBody InmuebleRegistroDto obj) {

        Inmueble objSalida = service.registraInmueble(obj);

        HashMap<String, Object> salida = new HashMap<>();

        salida.put("data", objSalida);

        salida.put("mensaje",
                "Registro exitoso con ID ==> "
                        + objSalida.getIdInmueble());

        return ResponseEntity.ok(salida);

    }

    @GetMapping
    public List<Inmueble> lstInmuebles() {

        return service.listaInmueble();

    }

    @GetMapping("/listaDisponibles")
    public List<Inmueble> listaDisponibles() {

        return service.listaDisponibles();

    }

    @GetMapping("/consultaDinamica")
    public List<Inmueble> consultaDinamica(

            @RequestParam(defaultValue = "-1")
            Integer idPropietario,

            @RequestParam(defaultValue = "-1")
            Integer idTipoInmueble,

            @RequestParam(defaultValue = "")
            String distrito,

            @RequestParam(defaultValue = "")
            String estado) {

        return service.consultaDinamica(
                idPropietario,
                idTipoInmueble,
                distrito,
                estado);

    }
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable int id,
            @RequestBody InmuebleRegistroDto dto) {

        service.actualizarInmueble(id, dto);

        return ResponseEntity.ok(Map.of(
                "mensaje",
                "Inmueble actualizado correctamente"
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