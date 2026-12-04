package com.empresa.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonProperty;
@Getter
@Setter
@Entity
@Table(name = "usuario")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_usuario")
	private int idUsuario;
	public Integer getIdUsuario() {
	    return idUsuario;
	}
	private String nombre;
	private String apellido;
	private String dni;
	private String login;
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private String password;
	private String correo;
	
	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@Column(name = "fecharegistro")
	private LocalDateTime fechaRegistro;
	
	private String estado;
	
	public String getNombreCompleto() {
		if (nombre != null && apellido != null) {
			return nombre.concat(" ").concat(apellido);	
		}else {
			return ""; 
		}
	}
}
