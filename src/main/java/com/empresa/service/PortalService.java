package com.empresa.service;

import com.empresa.security.UsuarioPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PortalService {

    @Autowired
    private JdbcTemplate jdbc;

    private boolean esPropietario(UsuarioPrincipal usuario) {

        return usuario.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("PROPIETARIO"));
    }

    private boolean esInquilino(UsuarioPrincipal usuario) {

        return usuario.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("INQUILINO"));
    }

    private String filtro(UsuarioPrincipal usuario) {

        if (esPropietario(usuario)) {
            return " pr.id_usuario = ? ";
        }

        if (esInquilino(usuario)) {
            return " iq.id_usuario = ? ";
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Acceso no autorizado"
        );
    }

    // MIS INMUEBLES

    public List<Map<String, Object>> misInmuebles(
            UsuarioPrincipal usuario) {

        if (!esPropietario(usuario)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN);
        }

        String sql = """
            SELECT
                i.id_inmueble AS idInmueble,
                t.nombre AS tipoInmueble,
                i.direccion,
                i.descripcion,
                i.area_m2 AS area,
                i.habitaciones,
                i.precio_alquiler AS precio,
                i.estado,
                u.departamento,
                u.provincia,
                u.distrito
            FROM inmueble i
            INNER JOIN propietario pr
                ON i.id_propietario = pr.id_propietario
            INNER JOIN tipo_inmueble t
                ON i.id_tipo_inmueble = t.id_tipo_inmueble
            INNER JOIN ubigeo u
                ON i.id_ubigeo = u.id_ubigeo
            WHERE pr.id_usuario = ?
            ORDER BY i.id_inmueble DESC
            """;

        return jdbc.queryForList(
                sql, usuario.getIdUsuario());
    }

    // MIS CONTRATOS

    public List<Map<String, Object>> misContratos(
            UsuarioPrincipal usuario) {

        String sql = """
            SELECT
                c.id_contrato AS idContrato,
                i.direccion AS inmueble,
                CONCAT(pr.nombres, ' ', pr.apellidos)
                    AS propietario,
                CONCAT(iq.nombres, ' ', iq.apellidos)
                    AS inquilino,
                c.fecha_inicio AS fechaInicio,
                c.fecha_fin AS fechafinal,
                c.monto_mensual AS monto,
                c.estado
            FROM contrato c
            INNER JOIN inmueble i
                ON c.id_inmueble = i.id_inmueble
            INNER JOIN propietario pr
                ON i.id_propietario = pr.id_propietario
            INNER JOIN inquilino iq
                ON c.id_inquilino = iq.id_inquilino
            WHERE
            """ + filtro(usuario)
                + " ORDER BY c.id_contrato DESC";

        return jdbc.queryForList(
                sql, usuario.getIdUsuario());
    }

    // MIS CUOTAS

    public List<Map<String, Object>> misCuotas(
            UsuarioPrincipal usuario) {

        String sql = """
            SELECT
                q.id_cuota AS idCuota,
                c.id_contrato AS idContrato,
                i.direccion AS inmueble,
                q.periodo,
                q.fecha_vencimiento AS fechaVencimiento,
                q.monto,
                q.estado,
                COALESCE((
                    SELECT SUM(p.monto_pagado)
                    FROM pago p
                    WHERE p.id_cuota = q.id_cuota
                    AND p.estado = 'REGISTRADO'
                ), 0) AS montoPagado,
                GREATEST(q.monto - COALESCE((
                    SELECT SUM(p.monto_pagado)
                    FROM pago p
                    WHERE p.id_cuota = q.id_cuota
                    AND p.estado = 'REGISTRADO'
                ), 0), 0) AS saldo
            FROM cuota q
            INNER JOIN contrato c
                ON q.id_contrato = c.id_contrato
            INNER JOIN inmueble i
                ON c.id_inmueble = i.id_inmueble
            INNER JOIN propietario pr
                ON i.id_propietario = pr.id_propietario
            INNER JOIN inquilino iq
                ON c.id_inquilino = iq.id_inquilino
            WHERE
            """ + filtro(usuario)
                + " ORDER BY q.fecha_vencimiento DESC";

        return jdbc.queryForList(
                sql, usuario.getIdUsuario());
    }

    // MIS PAGOS

    public List<Map<String, Object>> misPagos(
            UsuarioPrincipal usuario) {

        String sql = """
            SELECT
                p.id_pago AS idPago,
                q.id_cuota AS idCuota,
                c.id_contrato AS idContrato,
                i.direccion AS inmueble,
                q.periodo,
                p.fecha_pago AS fechaPago,
                p.monto_pagado AS monto,
                p.metodo_pago AS metodoPago,
                p.estado
            FROM pago p
            INNER JOIN cuota q
                ON p.id_cuota = q.id_cuota
            INNER JOIN contrato c
                ON q.id_contrato = c.id_contrato
            INNER JOIN inmueble i
                ON c.id_inmueble = i.id_inmueble
            INNER JOIN propietario pr
                ON i.id_propietario = pr.id_propietario
            INNER JOIN inquilino iq
                ON c.id_inquilino = iq.id_inquilino
            WHERE
            """ + filtro(usuario)
                + " ORDER BY p.fecha_pago DESC";

        return jdbc.queryForList(
                sql, usuario.getIdUsuario());
    }

    // MIS DATOS

    public Map<String, Object> misDatos(
            UsuarioPrincipal usuario) {

        String tabla;
        String rol;

        if (esPropietario(usuario)) {

            tabla = "propietario";
            rol = "PROPIETARIO";

        } else if (esInquilino(usuario)) {

            tabla = "inquilino";
            rol = "INQUILINO";

        } else {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN);
        }

        String sql = """
            SELECT
                p.nombres,
                p.apellidos,
                p.dni,
                p.telefono,
                p.correo,
                p.direccion,
                p.estado,
                u.departamento,
                u.provincia,
                u.distrito,
                us.login
            FROM
            """ + " " + tabla + " p " + """
            LEFT JOIN ubigeo u
                ON p.id_ubigeo = u.id_ubigeo
            INNER JOIN usuario us
                ON p.id_usuario = us.id_usuario
            WHERE p.id_usuario = ?
            """;

        List<Map<String, Object>> datos =
                jdbc.queryForList(
                        sql, usuario.getIdUsuario());

        if (datos.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No existe un perfil vinculado"
            );
        }

        Map<String, Object> resultado =
                new HashMap<>(datos.get(0));

        resultado.put("rol", rol);

        return resultado;
    }

    // DASHBOARD PERSONAL

    public Map<String, Object> resumen(
            UsuarioPrincipal usuario) {

        Map<String, Object> datos = misDatos(usuario);

        List<Map<String, Object>> contratos =
                misContratos(usuario);

        List<Map<String, Object>> cuotas =
                misCuotas(usuario);

        List<Map<String, Object>> pagos =
                misPagos(usuario);

        long contratosVigentes = contratos.stream()
                .filter(c -> "VIGENTE".equals(c.get("estado")))
                .count();

        long cuotasPendientes = cuotas.stream()
                .filter(c -> "PENDIENTE".equals(c.get("estado"))
                        || "PARCIAL".equals(c.get("estado"))
                        || "VENCIDA".equals(c.get("estado")))
                .count();

        BigDecimal totalPagado = pagos.stream()
                .filter(p -> "REGISTRADO".equals(p.get("estado")))
                .map(p -> new BigDecimal(
                        p.get("monto").toString()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldoPendiente = cuotas.stream()
                .filter(c -> "PENDIENTE".equals(c.get("estado"))
                        || "PARCIAL".equals(c.get("estado"))
                        || "VENCIDA".equals(c.get("estado")))
                .map(c -> new BigDecimal(
                        c.get("saldo").toString()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> resultado = new HashMap<>();

        resultado.put("rol", datos.get("rol"));
        resultado.put("nombres", datos.get("nombres"));
        resultado.put("apellidos", datos.get("apellidos"));

        resultado.put("totalContratos", contratos.size());
        resultado.put("contratosVigentes", contratosVigentes);
        resultado.put("totalCuotas", cuotas.size());
        resultado.put("cuotasPendientes", cuotasPendientes);
        resultado.put("totalPagos", pagos.size());
        resultado.put("totalPagado", totalPagado);
        resultado.put("saldoPendiente", saldoPendiente);

        if (esPropietario(usuario)) {

            List<Map<String, Object>> inmuebles =
                    misInmuebles(usuario);

            resultado.put("totalInmuebles", inmuebles.size());

            resultado.put("inmueblesAlquilados",
                    inmuebles.stream()
                            .filter(i -> "ALQUILADO"
                                    .equals(i.get("estado")))
                            .count());

            resultado.put("inmueblesDisponibles",
                    inmuebles.stream()
                            .filter(i -> "DISPONIBLE"
                                    .equals(i.get("estado")))
                            .count());
        }

        return resultado;
    }
}