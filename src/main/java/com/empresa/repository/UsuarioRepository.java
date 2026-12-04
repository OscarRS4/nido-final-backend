package com.empresa.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.empresa.dto.UsuarioConsultaDto;
import com.empresa.entity.Opcion;
import com.empresa.entity.Rol;
import com.empresa.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
	
	@Query("SELECT u FROM Usuario u WHERE u.login = :login AND u.password = :password")
    Optional<Usuario> login(@Param("login") String login, @Param("password") String password);

    @Query("SELECT p FROM Opcion p, RolHasOpcion ro, Rol r, UsuarioHasRol ur WHERE p.idOpcion = ro.opcion.idOpcion AND ro.rol.idRol = r.idRol AND r.idRol = ur.rol.idRol AND ur.usuario.idUsuario = :idUsuario")
    List<Opcion> traerEnlacesDeUsuario(@Param("idUsuario") Integer idUsuario);

    @Query("SELECT DISTINCT r FROM Rol r, UsuarioHasRol ur WHERE r.idRol = ur.rol.idRol AND ur.usuario.idUsuario = :idUsuario")
    List<Rol> traerRolesDeUsuario(@Param("idUsuario") int idUsuario);
    
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);

    boolean existsByDni(String dni);

    boolean existsByCorreo(String correo);
    @Query("""
    SELECT DISTINCT new com.empresa.dto.UsuarioConsultaDto(
        u.idUsuario,
        CONCAT(u.nombre, ' ', u.apellido),
        u.dni,
        u.login,
        u.correo,
        r.idRol,
        r.nombre,
        u.estado,
        u.fechaRegistro
    )
    FROM Usuario u
    INNER JOIN UsuarioHasRol ur
        ON u.idUsuario = ur.usuario.idUsuario
    INNER JOIN ur.rol r
    WHERE
        r.nombre IN ('ADMIN', 'JEFE', 'ASISTENTE')
        AND LOWER(CONCAT(u.nombre, ' ', u.apellido))
            LIKE LOWER(CONCAT('%', :nombre, '%'))
        AND u.dni LIKE CONCAT('%', :dni, '%')
        AND (:idRol = -1 OR r.idRol = :idRol)
        AND (:estado = '' OR u.estado = :estado)
    ORDER BY u.idUsuario DESC
    """)
    List<UsuarioConsultaDto> consultaDinamica(
            @Param("nombre") String nombre,
            @Param("dni") String dni,
            @Param("idRol") int idRol,
            @Param("estado") String estado);

    boolean existsByDniAndIdUsuarioNot(
            String dni, int idUsuario);

    boolean existsByCorreoAndIdUsuarioNot(
            String correo, int idUsuario);

    @Query("""
    SELECT DISTINCT u
    FROM Usuario u, UsuarioHasRol ur
    WHERE u.idUsuario = ur.usuario.idUsuario
    AND ur.rol.nombre = 'ADMIN'
    AND u.estado = 'ACTIVO'
    """)
    List<Usuario> listaAdministradoresActivos();
}
