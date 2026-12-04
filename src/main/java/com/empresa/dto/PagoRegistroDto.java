package com.empresa.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PagoRegistroDto {

    private Integer idCuota;
    private BigDecimal monto;
    private String metodoPago;

}