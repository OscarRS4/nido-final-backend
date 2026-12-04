package com.empresa.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.empresa.dto.*;
import com.empresa.security.UsuarioPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.empresa.entity.Rol;
import com.empresa.service.UsuarioService;

@RestController
@RequestMapping("/api/usuario")

public class UsuarioController {

    @Autowired
    private UsuarioService service;

    @PostMapping
    public ResponseEntity<?> registraUsuario(
            @RequestBody UsuarioRegistroDto dto) {

        UsuarioResponseDto obj = service.registraUsuario(dto);

        HashMap<String, Object> salida = new HashMap<>();

        salida.put("data", obj);
        salida.put("mensaje",
                "Registro exitoso con ID ==> " + obj.getIdUsuario());

        return ResponseEntity.ok(salida);
    }

    @GetMapping("/listaRoles")
    public List<Rol> listaRoles() {
        return service.listaRoles();
    }
    @GetMapping("/consultaDinamica")
    public List<UsuarioConsultaDto> consultaDinamica(

            @RequestParam(defaultValue = "") String nombre,

            @RequestParam(defaultValue = "") String dni,

            @RequestParam(defaultValue = "-1") int idRol,

            @RequestParam(defaultValue = "") String estado) {

        return service.consultaDinamica(
                nombre,
                dni,
                idRol,
                estado);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerUsuario(
            @PathVariable int id) {

        return ResponseEntity.ok(
                service.obtenerUsuario(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(
            @PathVariable int id,
            @RequestBody UsuarioActualizaDto dto) {

        return ResponseEntity.ok(Map.of(
                "mensaje", "Usuario actualizado correctamente",
                "data", service.actualizarUsuario(id, dto)
        ));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(
            @PathVariable int id,
            @RequestBody UsuarioEstadoDto dto,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        service.cambiarEstado(
                id,
                dto.getEstado(),
                usuario.getIdUsuario());

        return ResponseEntity.ok(Map.of(
                "mensaje", "Estado actualizado correctamente",
                "estado", dto.getEstado()
        ));
    }
}