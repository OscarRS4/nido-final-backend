package com.empresa.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PropietarioRegistroDto {

    private String nombres;
    private String apellidos;
    private String dni;
    private String telefono;
    private String correo;
    private String direccion;
    private Integer idUbigeo;
    private String estado;

    // Datos de acceso al sistema
    private String login;
    private String password;
}