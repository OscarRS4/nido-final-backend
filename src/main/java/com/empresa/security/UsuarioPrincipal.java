package com.empresa.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.empresa.entity.Opcion;
import com.empresa.entity.Rol;
import com.empresa.entity.Usuario;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UsuarioPrincipal implements UserDetails {

	private static final long serialVersionUID = 1L;

	private int idUsuario;
	private String login;
	private String password;
	private String nombreUsuario;
	private Collection<? extends GrantedAuthority> authorities;
	private List<Opcion> opciones;
	private boolean enabled;

	public static UsuarioPrincipal build(
			Usuario usuario,
			List<Rol> roles,
			List<Opcion> opciones) {

		List<GrantedAuthority> authorities = new ArrayList<>();

		for (Rol rol : roles) {
			authorities.add(
					new SimpleGrantedAuthority(rol.getNombre())
			);
		}

		return new UsuarioPrincipal(
				usuario.getIdUsuario(),
				usuario.getLogin(),
				usuario.getPassword(),
				usuario.getNombreCompleto(),
				authorities,
				opciones,
				"ACTIVO".equals(usuario.getEstado())
		);
	}

	@Override
	public String getUsername() {
		return login;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}

	public String getNombreCompleto() {
		return nombreUsuario;
	}
}