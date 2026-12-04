package com.empresa.serviceimpl;

import com.empresa.dto.InquilinoRegistroDto;
import com.empresa.dto.PersonaActualizaDto;
import com.empresa.entity.*;
import com.empresa.repository.*;
import com.empresa.service.InquilinoService;

import com.empresa.service.PersonaValidacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class InquilinoServiceImpl implements InquilinoService {

    @Autowired
    private InquilinoRepository repository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioHasRolRepository usuarioHasRolRepository;

    @Autowired
    private UbigeoRepository ubigeoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private PersonaValidacionService personaValidacion;

    @Override
    @Transactional
    public Inquilino registraInquilino(InquilinoRegistroDto dto) {

        // VALIDACIONES

        if (dto.getNombres() == null || dto.getNombres().isBlank()
                || dto.getApellidos() == null || dto.getApellidos().isBlank()
                || dto.getCorreo() == null || dto.getCorreo().isBlank()
                || dto.getDireccion() == null || dto.getDireccion().isBlank()
                || dto.getLogin() == null || dto.getLogin().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Complete los campos obligatorios");
        }

        if (dto.getDni() == null
                || !dto.getDni().matches("[0-9]{8}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El DNI debe contener 8 dígitos");
        }

        if (dto.getPassword() == null
                || dto.getPassword().length() < 8
                || dto.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Contraseña inválida");
        }

        if (!"ACTIVO".equals(dto.getEstado())
                && !"INACTIVO".equals(dto.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido");
        }

        // VALIDAR DUPLICADOS

        if (repository.existsByDni(dto.getDni())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El inquilino ya se encuentra registrado");
        }

        if (usuarioRepository.existsByDni(dto.getDni())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El DNI ya pertenece a un usuario");
        }

        if (usuarioRepository.existsByLogin(dto.getLogin().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El login ya existe");
        }

        if (usuarioRepository.existsByCorreo(dto.getCorreo().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya se encuentra registrado");
        }

        // VALIDAR UBIGEO

        if (dto.getIdUbigeo() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seleccione un distrito");
        }

        Ubigeo ubigeo = ubigeoRepository
                .findById(dto.getIdUbigeo())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El ubigeo no existe"));

        // OBTENER ROL INQUILINO

        Rol rol = rolRepository
                .findByEstadoAndNombreIn(
                        "ACTIVO",
                        List.of("INQUILINO"))
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El rol INQUILINO no está disponible"));

        // REGISTRAR USUARIO

        Usuario usuario = new Usuario();

        usuario.setNombre(dto.getNombres().trim());
        usuario.setApellido(dto.getApellidos().trim());
        usuario.setDni(dto.getDni());
        usuario.setCorreo(dto.getCorreo().trim());
        usuario.setLogin(dto.getLogin().trim());

        usuario.setPassword(
                passwordEncoder.encode(dto.getPassword()));

        usuario.setEstado(dto.getEstado());
        usuario.setFechaRegistro(LocalDateTime.now());

        Usuario usuarioRegistrado =
                usuarioRepository.save(usuario);

        // ASIGNAR ROL

        UsuarioHasRolPK pk = new UsuarioHasRolPK();

        pk.setIdUsuario(usuarioRegistrado.getIdUsuario());
        pk.setIdRol(rol.getIdRol());

        UsuarioHasRol usuarioHasRol = new UsuarioHasRol();

        usuarioHasRol.setUsuarioHasRolPk(pk);
        usuarioHasRol.setUsuario(usuarioRegistrado);
        usuarioHasRol.setRol(rol);

        usuarioHasRolRepository.save(usuarioHasRol);

        // REGISTRAR INQUILINO

        Inquilino inquilino = new Inquilino();

        inquilino.setNombres(dto.getNombres().trim());
        inquilino.setApellidos(dto.getApellidos().trim());
        inquilino.setDni(dto.getDni());
        inquilino.setTelefono(dto.getTelefono());
        inquilino.setCorreo(dto.getCorreo().trim());
        inquilino.setDireccion(dto.getDireccion().trim());
        inquilino.setEstado(dto.getEstado());
        inquilino.setUbigeo(ubigeo);
        inquilino.setUsuario(usuarioRegistrado);

        return repository.save(inquilino);

    }

    @Override
    @Transactional(readOnly = true)
    public List<Inquilino> listaInquilinos() {

        return repository.listaCompleta();

    }

    @Override
    @Transactional(readOnly = true)
    public List<Inquilino> consultaDinamica(
            String nombre,
            String dni,
            String estado) {

        return repository.consultaDinamica(
                nombre, dni, estado);

    }
    @Override
    @Transactional
    public void actualizarInquilino(
            int id,
            PersonaActualizaDto dto) {

        Inquilino inquilino = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inquilino no encontrado"));

        personaValidacion.validar(dto);

        if (repository.existsByDniAndIdInquilinoNot(
                dto.getDni(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El DNI ya se encuentra registrado");
        }

        Ubigeo ubigeo = ubigeoRepository
                .findById(dto.getIdUbigeo())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El ubigeo no existe"));

        personaValidacion.sincronizarUsuario(
                inquilino.getUsuario(), dto);

        inquilino.setNombres(dto.getNombres().trim());
        inquilino.setApellidos(dto.getApellidos().trim());
        inquilino.setDni(dto.getDni());
        inquilino.setTelefono(dto.getTelefono());
        inquilino.setCorreo(dto.getCorreo().trim());
        inquilino.setDireccion(dto.getDireccion().trim());
        inquilino.setUbigeo(ubigeo);

        repository.save(inquilino);
    }
    @Override
    @Transactional
    public void cambiarEstado(int id, String estado) {

        personaValidacion.validarEstado(estado);

        Inquilino inquilino = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inquilino no encontrado"));

        if (estado.equals(inquilino.getEstado())) {
            return;
        }

        if ("INACTIVO".equals(estado)
                && contratoRepository
                .existsByInquilino_IdInquilinoAndEstado(
                        id, "VIGENTE")) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El inquilino tiene contratos vigentes");
        }

        inquilino.setEstado(estado);

        personaValidacion.sincronizarEstado(
                inquilino.getUsuario(), estado);

        repository.save(inquilino);
    }

}