package com.empresa.security;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.empresa.entity.Opcion;
import com.empresa.entity.Rol;
import com.empresa.entity.Usuario;
import com.empresa.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.apachecommons.CommonsLog;
import com.empresa.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UsuarioSeguridadServiceImpl implements UserDetailsService {
	private final UsuarioRepository usuarioRepository;

	private static final Logger log =
	        LoggerFactory.getLogger(UsuarioSeguridadServiceImpl.class);

	public UsuarioSeguridadServiceImpl(UsuarioRepository usuarioRepository) {
	    this.usuarioRepository = usuarioRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String login)
			throws UsernameNotFoundException {

		log.info(">>> Buscando usuario: {}", login);

		Usuario usuario = usuarioRepository.findByLogin(login)
				.orElseThrow(() ->
						new UsernameNotFoundException(
								"Usuario no encontrado: " + login
						)
				);

		List<Rol> roles =
				usuarioRepository.traerRolesDeUsuario(usuario.getIdUsuario());

		List<Opcion> opciones =
				usuarioRepository.traerEnlacesDeUsuario(usuario.getIdUsuario());

		return UsuarioPrincipal.build(usuario, roles, opciones);
	}

}
