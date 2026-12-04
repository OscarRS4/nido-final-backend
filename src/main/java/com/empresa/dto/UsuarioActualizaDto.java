package com.empresa.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioActualizaDto {

    private String nombre;
    private String apellido;
    private String dni;
    private String correo;
    private String password;
}