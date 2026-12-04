package com.empresa.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRegistroDto {

    private String nombre;
    private String apellido;
    private String dni;
    private String login;
    private String password;
    private String correo;
    private String estado;
    private Integer idRol;

}