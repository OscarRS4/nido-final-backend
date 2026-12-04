package com.empresa.security;

import javax.crypto.SecretKey;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.empresa.entity.Opcion;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;

@Component
public class JwtProvider {

	 private final static Logger logger = LoggerFactory.getLogger(JwtProvider.class);

	 	@Value("${jwt.secret}")
	 	private String secret;
	    private int expiration = 36000;

	    private SecretKey getSigningKey() {
	        return Keys.hmacShaKeyFor(
	            Decoders.BASE64.decode(secret)
	        );
	    }
	    // Método original (lo dejamos para compatibilidad)
	    public String generateToken(Authentication authentication){
	        logger.info(">>> generateToken" );
	        UsuarioPrincipal usuarioPrincipal = (UsuarioPrincipal) authentication.getPrincipal();
	        return generateTokenWithClaims(usuarioPrincipal);
	    }
	    
	    // Nuevo método que incluye roles y opciones en el token
	    public String generateTokenWithClaims(UsuarioPrincipal usuarioPrincipal){
	        logger.info(">>> generateTokenWithClaims" );
	        
	        Map<String, Object> claims = new HashMap<>();
	        
	        // Información básica del usuario
	        claims.put("idUsuario", usuarioPrincipal.getIdUsuario());
	        claims.put("nombreCompleto", usuarioPrincipal.getNombreCompleto());
	        claims.put("login", usuarioPrincipal.getLogin());
	        
	        // Agregar roles (nombres)
	        List<String> rolesNombres = usuarioPrincipal.getAuthorities().stream().map(auth -> auth.getAuthority()).collect(Collectors.toList());
	        claims.put("roles", rolesNombres);
	        
	        // Agregar opciones
	        if (usuarioPrincipal.getOpciones() != null) {
	        	List<Opcion> lstOpciones = usuarioPrincipal.getOpciones();
	            claims.put("opciones", lstOpciones);
	        }
	        
	        return Jwts.builder()
	                .setClaims(claims)
	                .setSubject(usuarioPrincipal.getUsername())
	                .setIssuedAt(new Date())
	                .setExpiration(new Date(new Date().getTime() + expiration * 1000))
					.signWith(getSigningKey(), Jwts.SIG.HS512)
	                .compact();
	    }

	    public String getNombreUsuarioFromToken(String token) {
	        return Jwts.parser()
	                .verifyWith(getSigningKey())
	                .build()
	                .parseSignedClaims(token)
	                .getPayload()
	                .getSubject();
	    }

	    public boolean validateToken(String token) {
	        try {
	            Jwts.parser()
	                    .verifyWith(getSigningKey())
	                    .build()
	                    .parseSignedClaims(token);

	            return true;

	        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
	            logger.warn("Token JWT inválido: {}", e.getMessage());
	            return false;
	        }
	    }
}
