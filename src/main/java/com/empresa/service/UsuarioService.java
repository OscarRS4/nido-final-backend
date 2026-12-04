package com.empresa.service;

import java.util.List;

import com.empresa.dto.UsuarioActualizaDto;
import com.empresa.dto.UsuarioRegistroDto;
import com.empresa.dto.UsuarioResponseDto;
import com.empresa.dto.UsuarioConsultaDto;
import com.empresa.entity.Rol;
import com.empresa.entity.Usuario;

public interface UsuarioService {

	UsuarioResponseDto buscaPorId(int idUsuario);

	UsuarioResponseDto registraUsuario(UsuarioRegistroDto dto);

	List<Rol> listaRoles();

	List<UsuarioConsultaDto> consultaDinamica(
			String nombre,
			String dni,
			int idRol,
			String estado);
	Usuario obtenerUsuario(int idUsuario);

	UsuarioResponseDto actualizarUsuario(
			int idUsuario,
			UsuarioActualizaDto dto);

	void cambiarEstado(
			int idUsuario,
			String estado,
			int idUsuarioSesion);
}