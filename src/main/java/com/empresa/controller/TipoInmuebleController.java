package com.empresa.controller;

import com.empresa.dto.TipoInmuebleActualizaDto;
import com.empresa.entity.TipoInmueble;
import com.empresa.service.TipoInmuebleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tipoInmueble")

public class TipoInmuebleController {

    @Autowired
    private TipoInmuebleService service;

    @PostMapping
    public ResponseEntity<?> registra(
            @RequestBody TipoInmueble obj) {

        TipoInmueble objSalida =
                service.registraTipoInmueble(obj);

        HashMap<String, Object> salida = new HashMap<>();

        salida.put("data", objSalida);

        salida.put("mensaje",
                "Registro exitoso con ID ==> "
                        + objSalida.getIdTipoInmueble());

        return ResponseEntity.ok(salida);

    }

    @GetMapping
    public List<TipoInmueble> listaTipoInmueble() {

        return service.listaTipoInmueble();

    }

    @GetMapping("/listaActivos")
    public List<TipoInmueble> listaActivos() {

        return service.listaActivos();

    }

    @GetMapping("/consultaDinamica")
    public List<TipoInmueble> consultaDinamica(

            @RequestParam(defaultValue = "") String nombre,

            @RequestParam(defaultValue = "") String estado) {

        return service.consultaDinamica(nombre, estado);

    }
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable int id,
            @RequestBody TipoInmuebleActualizaDto dto) {

        service.actualizarTipoInmueble(id, dto);

        return ResponseEntity.ok(Map.of(
                "mensaje",
                "Tipo de inmueble actualizado correctamente"
        ));

    }

}