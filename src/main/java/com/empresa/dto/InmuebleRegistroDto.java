package com.empresa.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InmuebleRegistroDto {

    private Integer idPropietario;
    private Integer idTipoInmueble;
    private Integer idUbigeo;
    private String direccion;
    private String descripcion;
    private BigDecimal area;
    private Integer habitaciones;
    private BigDecimal precio;

}