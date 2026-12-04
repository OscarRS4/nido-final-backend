package com.empresa.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonaActualizaDto {

    private String nombres;
    private String apellidos;
    private String dni;
    private String telefono;
    private String correo;
    private String direccion;
    private Integer idUbigeo;
    private String password;
}