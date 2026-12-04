package com.empresa.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtTokenFilter extends OncePerRequestFilter {

	private static final Logger logger =
			LoggerFactory.getLogger(JwtTokenFilter.class);

	private final JwtProvider jwtProvider;
	private final UserDetailsService userDetailsService;

	public JwtTokenFilter(
			JwtProvider jwtProvider,
			UserDetailsService userDetailsService) {

		this.jwtProvider = jwtProvider;
		this.userDetailsService = userDetailsService;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest req,
			HttpServletResponse res,
			FilterChain filterChain)
			throws ServletException, IOException {

		try {

			String token = getToken(req);

			if (token != null && jwtProvider.validateToken(token)) {

				String login =
						jwtProvider.getNombreUsuarioFromToken(token);

				UserDetails usuario =
						userDetailsService.loadUserByUsername(login);

				if (usuario.isEnabled()
						&& usuario.isAccountNonLocked()
						&& usuario.isAccountNonExpired()
						&& usuario.isCredentialsNonExpired()) {

					UsernamePasswordAuthenticationToken auth =
							new UsernamePasswordAuthenticationToken(
									usuario,
									null,
									usuario.getAuthorities());

					SecurityContextHolder.getContext()
							.setAuthentication(auth);

				} else {

					SecurityContextHolder.clearContext();
				}
			}

		} catch (Exception e) {

			SecurityContextHolder.clearContext();

			logger.warn("No se pudo autenticar la petición");
		}

		filterChain.doFilter(req, res);
	}

	private String getToken(HttpServletRequest request) {

		String header = request.getHeader("Authorization");

		if (header != null && header.startsWith("Bearer ")) {
			return header.substring(7);
		}

		return null;
	}
}