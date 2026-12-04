package com.empresa.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.dto.UsuarioLoginDto;
import com.empresa.security.JwtProvider;
import com.empresa.security.UsuarioPrincipal;

import lombok.RequiredArgsConstructor;
import lombok.extern.apachecommons.CommonsLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@RestController
@RequestMapping("/api/auth")

public class AuthController {

	private static final Logger log =
	        LoggerFactory.getLogger(AuthController.class);
	 private final AuthenticationManager authenticationManager;
	 private final JwtProvider jwtProvider;
	 
	 public AuthController(
		        AuthenticationManager authenticationManager,
		        JwtProvider jwtProvider) {

		    this.authenticationManager = authenticationManager;
		    this.jwtProvider = jwtProvider;
		}
	 @PostMapping("/login")
	    public ResponseEntity<?> login(@RequestBody UsuarioLoginDto loginUsuario){


	        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUsuario.getLogin(), loginUsuario.getPassword()));


	        //Generacion del Token
	        SecurityContextHolder.getContext().setAuthentication(authentication);
	        String token = jwtProvider.generateToken(authentication);

	        //Validaciones en la base de datos
	        UsuarioPrincipal usuario = (UsuarioPrincipal)authentication.getPrincipal();

	        Map<String, Object> response = new HashMap<>();
	        response.put("bearer", "Bearer");
	        response.put("token", token);
	        
	        return ResponseEntity.ok(response);
	    }
}
