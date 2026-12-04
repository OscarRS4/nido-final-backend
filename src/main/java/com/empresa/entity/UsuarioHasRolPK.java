package com.empresa.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
@Embeddable
public class UsuarioHasRolPK implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "id_usuario")
	private int idUsuario;

	@Column(name = "id_rol")
	private int idRol;
}