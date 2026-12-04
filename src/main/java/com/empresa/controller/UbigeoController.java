package com.empresa.controller;

import com.empresa.entity.Ubigeo;
import com.empresa.repository.UbigeoRepository;
import com.empresa.service.UbigeoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ubigeo")

public class UbigeoController {

    @Autowired
    private UbigeoService service;

    @GetMapping("/listaDepartamento")
    public List<String> lstDepartamento(){
        return service.listaDepartamento();
    }
    @GetMapping("/listaProvincia/{dep}")
    public List<String> lstProvincia(@PathVariable String dep){
        return service.listaProvincia(dep);
    }
    @GetMapping("/listaDistrito/{dep}/{pro}")
    public List<Ubigeo> lstDistrito(@PathVariable String dep, @PathVariable String pro){
        return service.listaDistrito(dep, pro);
    }

}
