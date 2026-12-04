package com.empresa.service;

import com.empresa.dto.PersonaActualizaDto;
import com.empresa.entity.Usuario;
import com.empresa.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PersonaValidacionService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void validar(PersonaActualizaDto dto) {

        if (dto.getNombres() == null
                || dto.getNombres().isBlank()
                || dto.getApellidos() == null
                || dto.getApellidos().isBlank()
                || dto.getDni() == null
                || !dto.getDni().matches("[0-9]{8}")
                || dto.getCorreo() == null
                || !dto.getCorreo().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || dto.getDireccion() == null
                || dto.getDireccion().isBlank()
                || dto.getIdUbigeo() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Datos inválidos o incompletos");
        }

        if (dto.getPassword() != null
                && !dto.getPassword().isEmpty()
                && (dto.getPassword().length() < 8
                || dto.getPassword().getBytes(
                java.nio.charset.StandardCharsets.UTF_8
        ).length > 72)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Contraseña inválida");
        }
    }

    public void validarEstado(String estado) {

        if (!"ACTIVO".equals(estado)
                && !"INACTIVO".equals(estado)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido");
        }
    }

    public void sincronizarUsuario(
            Usuario usuario,
            PersonaActualizaDto dto) {

        if (usuario == null) {

            if (dto.getPassword() != null
                    && !dto.getPassword().isEmpty()) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El perfil no tiene una cuenta vinculada");
            }

            if (usuarioRepository.existsByDni(dto.getDni())
                    || usuarioRepository.existsByCorreo(
                    dto.getCorreo().trim())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El DNI o correo pertenece a otro usuario");
            }

            return;
        }

        if (usuarioRepository.existsByDniAndIdUsuarioNot(
                dto.getDni(), usuario.getIdUsuario())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El DNI ya pertenece a otro usuario");
        }

        if (usuarioRepository.existsByCorreoAndIdUsuarioNot(
                dto.getCorreo().trim(),
                usuario.getIdUsuario())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya se encuentra registrado");
        }

        usuario.setNombre(dto.getNombres().trim());
        usuario.setApellido(dto.getApellidos().trim());
        usuario.setDni(dto.getDni());
        usuario.setCorreo(dto.getCorreo().trim());

        if (dto.getPassword() != null
                && !dto.getPassword().isEmpty()) {

            usuario.setPassword(
                    passwordEncoder.encode(dto.getPassword()));
        }

        usuarioRepository.save(usuario);
    }

    public void sincronizarEstado(
            Usuario usuario,
            String estado) {

        if (usuario != null) {

            usuario.setEstado(estado);

            usuarioRepository.save(usuario);
        }
    }
}
