package com.empresa.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContratoRegistroDto {

    private Integer idInmueble;
    private Integer idInquilino;
    private LocalDate fechaInicio;
    private LocalDate fechafinal;
    private BigDecimal monto;

}