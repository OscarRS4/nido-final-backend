package com.empresa.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;

import com.empresa.dto.UsuarioActualizaDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.empresa.dto.UsuarioConsultaDto;
import com.empresa.dto.UsuarioRegistroDto;
import com.empresa.dto.UsuarioResponseDto;
import com.empresa.entity.Usuario;
import com.empresa.entity.Rol;
import com.empresa.entity.UsuarioHasRol;
import com.empresa.entity.UsuarioHasRolPK;
import com.empresa.repository.UsuarioRepository;
import com.empresa.repository.RolRepository;
import com.empresa.repository.UsuarioHasRolRepository;
import com.empresa.service.UsuarioService;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repository;
    private final RolRepository rolRepository;
    private final UsuarioHasRolRepository usuarioHasRolRepository;
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    public UsuarioServiceImpl(
            UsuarioRepository repository,
            RolRepository rolRepository,
            UsuarioHasRolRepository usuarioHasRolRepository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.rolRepository = rolRepository;
        this.usuarioHasRolRepository = usuarioHasRolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UsuarioResponseDto buscaPorId(int idUsuario) {

        Usuario objUsuario = repository.findById(idUsuario)
                .orElse(null);

        if (objUsuario == null) {
            return null;
        }

        UsuarioResponseDto objDto = new UsuarioResponseDto();

        objDto.setIdUsuario(objUsuario.getIdUsuario());
        objDto.setNombreCompleto(objUsuario.getNombreCompleto());
        objDto.setDni(objUsuario.getDni());
        objDto.setCorreo(objUsuario.getCorreo());

        return objDto;
    }

    @Override
    public List<Rol> listaRoles() {

        return rolRepository.findByEstadoAndNombreIn(
                "ACTIVO",
                List.of("ADMIN", "JEFE", "ASISTENTE"));
    }

    @Override
    @Transactional
    public UsuarioResponseDto registraUsuario(UsuarioRegistroDto dto) {

        // Validar datos obligatorios
        if (dto.getNombre() == null || dto.getNombre().isBlank()
                || dto.getApellido() == null || dto.getApellido().isBlank()
                || dto.getDni() == null || !dto.getDni().matches("[0-9]{8}")
                || dto.getLogin() == null || dto.getLogin().isBlank()
                || dto.getCorreo() == null || dto.getCorreo().isBlank()
                || dto.getPassword() == null
                || dto.getPassword().length() < 8
                || dto.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
                || dto.getIdRol() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Datos del usuario inválidos o incompletos");
        }

        // Validar login
        if (repository.existsByLogin(dto.getLogin())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El nombre de usuario ya existe");
        }

        // Validar DNI
        if (repository.existsByDni(dto.getDni())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El DNI ya se encuentra registrado");
        }

        // Validar correo
        if (repository.existsByCorreo(dto.getCorreo())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya se encuentra registrado");
        }

        // Buscar rol
        Rol objRol = rolRepository.findById(dto.getIdRol())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El rol seleccionado no existe"));

        // Validar roles administrativos permitidos
        if (!List.of("ADMIN", "JEFE", "ASISTENTE")
                .contains(objRol.getNombre())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El rol seleccionado no está permitido para este registro");
        }

        // Validar estado
        if (!"ACTIVO".equals(dto.getEstado())
                && !"INACTIVO".equals(dto.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado de usuario inválido");
        }

        // Registrar usuario
        Usuario objUsuario = new Usuario();

        objUsuario.setNombre(dto.getNombre());
        objUsuario.setApellido(dto.getApellido());
        objUsuario.setDni(dto.getDni());
        objUsuario.setLogin(dto.getLogin());
        objUsuario.setPassword(
                passwordEncoder.encode(dto.getPassword()));
        objUsuario.setCorreo(dto.getCorreo());
        objUsuario.setEstado(dto.getEstado());
        objUsuario.setFechaRegistro(LocalDateTime.now());

        Usuario usuarioRegistrado = repository.save(objUsuario);

        // Crear clave primaria compuesta
        UsuarioHasRolPK pk = new UsuarioHasRolPK();

        pk.setIdUsuario(usuarioRegistrado.getIdUsuario());
        pk.setIdRol(dto.getIdRol());

        // Asignar rol al usuario
        UsuarioHasRol objUsuarioHasRol = new UsuarioHasRol();

        objUsuarioHasRol.setUsuarioHasRolPk(pk);
        objUsuarioHasRol.setUsuario(usuarioRegistrado);
        objUsuarioHasRol.setRol(objRol);

        usuarioHasRolRepository.save(objUsuarioHasRol);

        return buscaPorId(usuarioRegistrado.getIdUsuario());
    }
    @Override
    @Transactional(readOnly = true)
    public List<UsuarioConsultaDto> consultaDinamica(
            String nombre,
            String dni,
            int idRol,
            String estado) {

        return repository.consultaDinamica(
                nombre,
                dni,
                idRol,
                estado);
    }
    @Override
    @Transactional(readOnly = true)
    public Usuario obtenerUsuario(int idUsuario) {
        validarUsuarioInterno(idUsuario);
        return repository.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"));
    }
    @Override
    @Transactional
    public UsuarioResponseDto actualizarUsuario(
            int idUsuario,
            UsuarioActualizaDto dto) {

        Usuario usuario = obtenerUsuario(idUsuario);

        if (dto.getNombre() == null
                || dto.getNombre().isBlank()
                || dto.getApellido() == null
                || dto.getApellido().isBlank()
                || dto.getDni() == null
                || !dto.getDni().matches("[0-9]{8}")
                || dto.getCorreo() == null
                || !dto.getCorreo().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Datos inválidos o incompletos");
        }

        if (repository.existsByDniAndIdUsuarioNot(
                dto.getDni(), idUsuario)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El DNI ya se encuentra registrado");
        }

        if (repository.existsByCorreoAndIdUsuarioNot(
                dto.getCorreo(), idUsuario)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya se encuentra registrado");
        }

        usuario.setNombre(dto.getNombre().trim());
        usuario.setApellido(dto.getApellido().trim());
        usuario.setDni(dto.getDni());
        usuario.setCorreo(dto.getCorreo().trim());

        // Actualizar contraseña solamente si fue ingresada

        if (dto.getPassword() != null
                && !dto.getPassword().isEmpty()) {

            if (dto.getPassword().length() < 8
                    || dto.getPassword().getBytes(
                    java.nio.charset.StandardCharsets.UTF_8
            ).length > 72) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Contraseña inválida");
            }

            usuario.setPassword(
                    passwordEncoder.encode(dto.getPassword()));
        }

        repository.save(usuario);

        // Sincronizar datos de perfiles vinculados

        jdbcTemplate.update("""
        UPDATE propietario
        SET nombres = ?, apellidos = ?, dni = ?, correo = ?
        WHERE id_usuario = ?
        """,
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getDni(),
                usuario.getCorreo(),
                idUsuario);

        jdbcTemplate.update("""
        UPDATE inquilino
        SET nombres = ?, apellidos = ?, dni = ?, correo = ?
        WHERE id_usuario = ?
        """,
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getDni(),
                usuario.getCorreo(),
                idUsuario);

        return buscaPorId(idUsuario);
    }
    @Override
    @Transactional
    public void cambiarEstado(
            int idUsuario,
            String estado,
            int idUsuarioSesion) {

        if (!"ACTIVO".equals(estado)
                && !"INACTIVO".equals(estado)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido");
        }

        // Serializar cambios de estado de usuarios
        // mediante el bloqueo del rol ADMIN.

        jdbcTemplate.queryForList("""
        SELECT id_rol
        FROM rol
        WHERE nombre = 'ADMIN'
        FOR UPDATE
        """);

        Usuario usuario = obtenerUsuario(idUsuario);

        if ("INACTIVO".equals(estado)) {

            // Impedir desactivar la propia cuenta

            if (idUsuario == idUsuarioSesion) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No puedes desactivar tu propia cuenta");
            }

            // Proteger al último administrador activo

            List<Usuario> administradores =
                    repository.listaAdministradoresActivos();

            boolean esAdministrador = administradores.stream()
                    .anyMatch(u -> u.getIdUsuario() == idUsuario);

            if (esAdministrador && administradores.size() <= 1) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No puedes desactivar al último administrador activo");
            }
        }

        // No reactivar cuentas con perfiles inactivos

        if ("ACTIVO".equals(estado)) {

            Integer propietarios = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM propietario
            WHERE id_usuario = ?
            AND estado = 'INACTIVO'
            """, Integer.class, idUsuario);

            Integer inquilinos = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM inquilino
            WHERE id_usuario = ?
            AND estado = 'INACTIVO'
            """, Integer.class, idUsuario);

            if (propietarios > 0 || inquilinos > 0) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Primero debes reactivar el perfil vinculado");
            }
        }

        usuario.setEstado(estado);

        repository.save(usuario);
    }
    private void validarUsuarioInterno(int idUsuario) {

        List<Rol> roles =
                repository.traerRolesDeUsuario(idUsuario);

        boolean esInterno = roles.stream()
                .anyMatch(rol ->
                        List.of("ADMIN", "JEFE", "ASISTENTE")
                                .contains(rol.getNombre()));

        boolean esExterno = roles.stream()
                .anyMatch(rol ->
                        List.of("PROPIETARIO", "INQUILINO")
                                .contains(rol.getNombre()));

        if (!esInterno || esExterno) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administre este usuario desde su propio módulo");
        }
    }
}