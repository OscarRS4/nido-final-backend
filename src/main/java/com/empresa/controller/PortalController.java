package com.empresa.controller;

import com.empresa.security.UsuarioPrincipal;
import com.empresa.service.PortalService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portal")

public class PortalController {

    @Autowired
    private PortalService service;

    @GetMapping("/resumen")
    public Map<String, Object> resumen(
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        return service.resumen(usuario);
    }

    @GetMapping("/misInmuebles")
    public List<Map<String, Object>> misInmuebles(
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        return service.misInmuebles(usuario);
    }

    @GetMapping("/misContratos")
    public List<Map<String, Object>> misContratos(
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        return service.misContratos(usuario);
    }

    @GetMapping("/misCuotas")
    public List<Map<String, Object>> misCuotas(
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        return service.misCuotas(usuario);
    }

    @GetMapping("/misPagos")
    public List<Map<String, Object>> misPagos(
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        return service.misPagos(usuario);
    }

    @GetMapping("/misDatos")
    public Map<String, Object> misDatos(
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        return service.misDatos(usuario);
    }
}
