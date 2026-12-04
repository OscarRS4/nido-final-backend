package com.empresa.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;

import com.empresa.dto.PersonaActualizaDto;
import com.empresa.dto.PropietarioRegistroDto;
import com.empresa.entity.*;
import com.empresa.repository.*;
import com.empresa.service.PersonaValidacionService;
import com.empresa.service.PropietarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class PropietarioServiceImpl
        implements PropietarioService {

    @Autowired
    private PropietarioRepository repository;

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
    public Propietario registraPropietario(
            PropietarioRegistroDto dto) {

        // VALIDAR DATOS OBLIGATORIOS

        if (dto.getNombres() == null
                || dto.getNombres().isBlank()
                || dto.getApellidos() == null
                || dto.getApellidos().isBlank()
                || dto.getDni() == null
                || !dto.getDni().matches("[0-9]{8}")
                || dto.getCorreo() == null
                || dto.getCorreo().isBlank()
                || dto.getDireccion() == null
                || dto.getDireccion().isBlank()
                || dto.getLogin() == null
                || dto.getLogin().isBlank()
                || dto.getPassword() == null
                || dto.getPassword().length() < 8
                || dto.getPassword().getBytes(
                java.nio.charset.StandardCharsets.UTF_8
        ).length > 72
                || dto.getIdUbigeo() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Datos inválidos o incompletos");
        }

        // VALIDAR ESTADO

        if (!"ACTIVO".equals(dto.getEstado())
                && !"INACTIVO".equals(dto.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido");
        }

        // VALIDAR DNI DEL PROPIETARIO

        if (repository.existsByDni(dto.getDni())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El propietario ya se encuentra registrado");
        }

        // VALIDAR DNI DEL USUARIO

        if (usuarioRepository.existsByDni(dto.getDni())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El DNI ya tiene una cuenta de usuario");
        }

        // VALIDAR LOGIN

        if (usuarioRepository.existsByLogin(dto.getLogin())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El nombre de usuario ya existe");
        }

        // VALIDAR CORREO

        if (usuarioRepository.existsByCorreo(dto.getCorreo())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya se encuentra registrado");
        }

        // BUSCAR UBIGEO

        Ubigeo ubigeo = ubigeoRepository
                .findById(dto.getIdUbigeo())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El ubigeo seleccionado no existe"));

        // BUSCAR ROL PROPIETARIO

        Rol rol = rolRepository
                .findByEstadoAndNombreIn(
                        "ACTIVO",
                        List.of("PROPIETARIO"))
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El rol PROPIETARIO no está disponible"));

        // CREAR CUENTA DE USUARIO

        Usuario usuario = new Usuario();

        usuario.setNombre(dto.getNombres());
        usuario.setApellido(dto.getApellidos());
        usuario.setDni(dto.getDni());
        usuario.setCorreo(dto.getCorreo());
        usuario.setLogin(dto.getLogin());
        usuario.setPassword(
                passwordEncoder.encode(dto.getPassword()));
        usuario.setEstado(dto.getEstado());
        usuario.setFechaRegistro(LocalDateTime.now());

        Usuario usuarioRegistrado =
                usuarioRepository.save(usuario);

        // ASIGNAR ROL PROPIETARIO

        UsuarioHasRolPK pk = new UsuarioHasRolPK();

        pk.setIdUsuario(usuarioRegistrado.getIdUsuario());
        pk.setIdRol(rol.getIdRol());

        UsuarioHasRol usuarioHasRol = new UsuarioHasRol();

        usuarioHasRol.setUsuarioHasRolPk(pk);
        usuarioHasRol.setUsuario(usuarioRegistrado);
        usuarioHasRol.setRol(rol);

        usuarioHasRolRepository.save(usuarioHasRol);

        // REGISTRAR PROPIETARIO

        Propietario propietario = new Propietario();

        propietario.setNombres(dto.getNombres());
        propietario.setApellidos(dto.getApellidos());
        propietario.setDni(dto.getDni());
        propietario.setTelefono(dto.getTelefono());
        propietario.setCorreo(dto.getCorreo());
        propietario.setDireccion(dto.getDireccion());
        propietario.setUbigeo(ubigeo);
        propietario.setEstado(dto.getEstado());
        propietario.setUsuario(usuarioRegistrado);

        return repository.save(propietario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Propietario> listaPropietario() {

        return repository.listaCompleta();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Propietario> consultaDinamica(
            String nombre,
            String dni,
            String estado) {

        return repository.consultaDinamica(
                nombre,
                dni,
                estado);
    }
    @Override
    @Transactional
    public void actualizarPropietario(
            int id,
            PersonaActualizaDto dto) {

        Propietario propietario = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Propietario no encontrado"));

        personaValidacion.validar(dto);

        if (repository.existsByDniAndIdPropietarioNot(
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
                propietario.getUsuario(), dto);

        propietario.setNombres(dto.getNombres().trim());
        propietario.setApellidos(dto.getApellidos().trim());
        propietario.setDni(dto.getDni());
        propietario.setTelefono(dto.getTelefono());
        propietario.setCorreo(dto.getCorreo().trim());
        propietario.setDireccion(dto.getDireccion().trim());
        propietario.setUbigeo(ubigeo);

        repository.save(propietario);
    }
    @Override
    @Transactional
    public void cambiarEstado(int id, String estado) {

        personaValidacion.validarEstado(estado);

        Propietario propietario = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Propietario no encontrado"));

        if (estado.equals(propietario.getEstado())) {
            return;
        }

        if ("INACTIVO".equals(estado)
                && contratoRepository
                .existsByInmueble_Propietario_IdPropietarioAndEstado(
                        id, "VIGENTE")) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El propietario tiene contratos vigentes");
        }

        propietario.setEstado(estado);

        personaValidacion.sincronizarEstado(
                propietario.getUsuario(), estado);

        repository.save(propietario);
    }
}