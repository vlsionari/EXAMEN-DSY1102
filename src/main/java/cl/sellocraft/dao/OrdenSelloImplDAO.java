package cl.sellocraft.dao;

import cl.sellocraft.excepciones.PersistenciaException;
import cl.sellocraft.dao.OrdenSelloDAO;
import cl.sellocraft.modelos.OrdenSello;
import cl.sellocraft.modelos.SelloManual;
import cl.sellocraft.modelos.SelloAutomatico;
import cl.sellocraft.modelos.Comprador;
import cl.sellocraft.modelos.EstadoSolicitud;
import cl.sellocraft.persistencia.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdenSelloImplDAO implements OrdenSelloDAO {

    @Override
    public void registrar(OrdenSello orden) {

        String sqlOrden = "INSERT INTO orden_sello "
                + "(codigo_orden, descripcion, cantidad, estado, "
                + "tipo_sello, codigo_comprador) "
                + "VALUES (?,?,?,?,?,?)";

        String sqlManual = "INSERT INTO sello_manual "
                + "(codigo_orden, cantidad_caracteres, material) "
                + "VALUES (?,?,?)";

        String sqlAutomatico = "INSERT INTO sello_automatico "
                + "(codigo_orden, tamano, tinta) "
                + "VALUES (?,?,?)";

        String tipo;

        if (orden instanceof SelloManual) {
            tipo = "MANUAL";

        } else if (orden instanceof SelloAutomatico) {
            tipo = "AUTOMATICO";

        } else {
            throw new PersistenciaException(
                    "Tipo de sello invalido"
            );
        }

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sqlOrden)) {

            conexion.setAutoCommit(false);

            try {


                ps.setString(1, orden.getCodigo());
                ps.setString(2, orden.getDescripcion());
                ps.setInt(3, orden.getCantidadUnidades());
                ps.setString(4, "Pendiente");
                ps.setString(5, tipo);
                ps.setString(6, orden.getComprador().getCodigo());

                int filas = ps.executeUpdate();

                if (filas != 1) {
                    throw new PersistenciaException(
                            "No se pudo registrar la orden"
                    );
                }


                if (orden instanceof SelloManual) {

                    SelloManual manual = (SelloManual) orden;

                    try (PreparedStatement psManual =
                                 conexion.prepareStatement(sqlManual)) {

                        psManual.setString(1, manual.getCodigo());
                        psManual.setInt(2, manual.getCaracteres());

                        if (manual.getMaterial().equals("Goma")) {
                            psManual.setString(3, "goma");
                        } else {
                            psManual.setString(3, "polímero");
                        }

                        int filasManual = psManual.executeUpdate();

                        if (filasManual != 1) {
                            throw new PersistenciaException(
                                    "No se pudo registrar el sello manual"
                            );
                        }
                    }


                } else if (orden instanceof SelloAutomatico) {

                    SelloAutomatico automatico = (SelloAutomatico) orden;

                    try (PreparedStatement psAutomatico =
                                 conexion.prepareStatement(sqlAutomatico)) {

                        psAutomatico.setString(1, automatico.getCodigo());

                        if (automatico.getTamano().equals("pequeño")) {
                            psAutomatico.setString(2, "pequeño");
                        } else {
                            psAutomatico.setString(2, "grande");
                        }

                        if (automatico.getTinta().equals("Negra")) {
                            psAutomatico.setString(3, "negra");
                        } else {
                            psAutomatico.setString(3, "color");
                        }

                        int filasAutomatico = psAutomatico.executeUpdate();

                        if (filasAutomatico != 1) {
                            throw new PersistenciaException(
                                    "No se pudo registrar el sello automatico"
                            );
                        }
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {


                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al registrar orden: " + e.getMessage(), e
            );
        }
    }
    @Override
    public OrdenSello buscarPorCodigo(String codigo) {
        String sql= "SELECT o.*, c.nombre, c.correo, "
                + "m.cantidad_caracteres, m.material, "
                + "a.tamano, a.tinta "
                + "FROM orden_sello o "
                + "INNER JOIN comprador c "
                + "ON o.codigo_comprador = c.codigo_comprador "
                + "LEFT JOIN sello_manual m "
                + "ON o.codigo_orden = m.codigo_orden "
                + "LEFT JOIN sello_automatico a "
                + "ON o.codigo_orden = a.codigo_orden "
                + "WHERE o.codigo_orden = ?";

        try(Connection conexion= ConexionDB.obtenerConexion();
            PreparedStatement ps= conexion.prepareStatement(sql)){

            ps.setString(1,codigo);
            try (ResultSet rs= ps.executeQuery()){
                if (rs.next()){
                    Comprador comprador= new Comprador(
                            rs.getString("codigo_comprador"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                    OrdenSello orden;
                    String tipo= rs.getString("tipo_sello");
                    String descripcion= rs.getString("descripcion");
                    int cantidad= rs.getInt("cantidad");

                    if (tipo.equals("MANUAL")){
                        String material;

                        if ("goma".equals(rs.getString("material"))){
                            material="Goma";
                        } else if ("polímero".equals(rs.getString("material"))) {
                            material="Polimero";

                        }else {
                            throw new PersistenciaException("Material invalido");
                        }

                        orden = new SelloManual(
                                rs.getString("codigo_orden"),
                                descripcion,
                                cantidad,
                                comprador,
                                rs.getInt("cantidad_caracteres"),
                                material
                        );
                    } else if (tipo.equals("AUTOMATICO")) {

                        String tamano;
                        String tinta;

                        if ("pequeño".equals(rs.getString("tamano"))){
                            tamano="pequeño";
                        } else if ("grande".equals(rs.getString("tamano"))) {
                            tamano= "Grande";

                        }else {
                            throw new PersistenciaException("Tamaño invalido");
                        }

                        if ("negra".equals(rs.getString("tinta"))){
                            tinta= "Negra";
                        } else if ("color".equals(rs.getString("tinta"))) {
                            tinta= "Color";
                        }else {
                            throw new PersistenciaException("Tinta invalida");
                        }

                        orden = new SelloAutomatico(
                                rs.getString("codigo_orden"),
                                descripcion,
                                cantidad,
                                comprador,
                                tamano,
                                tinta
                        );

                    }else {
                        throw new PersistenciaException("Tipo de sello invalido");
                    }

                    String estado= rs.getString("estado");

                    if (estado.equals("Pendiente")){
                        orden.setEstado(EstadoSolicitud.PENDIENTE);
                    } else if (estado.equals("En proceso")) {
                        orden.setEstado(EstadoSolicitud.EN_PROCESO);

                    } else if (estado.equals("Finalizada")) {
                        orden.setEstado(EstadoSolicitud.FINALIZADA);
                    }else {
                        throw new PersistenciaException("Estado invalido");
                    }
                    return orden;

                }
            }
        }catch (SQLException e){
            throw new PersistenciaException("Error al buscar orden: "+e.getMessage(),e);
        }
        return null;
    }

    @Override
    public List<OrdenSello> listar() {
        String sql = "SELECT o.*, c.nombre, c.correo, "
                + "m.cantidad_caracteres, m.material, "
                + "a.tamano, a.tinta "
                + "FROM orden_sello o "
                + "INNER JOIN comprador c "
                + "ON o.codigo_comprador = c.codigo_comprador "
                + "LEFT JOIN sello_manual m "
                + "ON o.codigo_orden = m.codigo_orden "
                + "LEFT JOIN sello_automatico a "
                + "ON o.codigo_orden = a.codigo_orden";

        List<OrdenSello> ordenes = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Comprador comprador = new Comprador(
                        rs.getString("codigo_comprador"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );

                OrdenSello orden;

                String tipo = rs.getString("tipo_sello");
                String descripcion = rs.getString("descripcion");
                int cantidad = rs.getInt("cantidad");

                if (tipo.equals("MANUAL")) {

                    String material;

                    if ("goma".equals(rs.getString("material"))) {
                        material = "Goma";
                    } else if ("polímero".equals(rs.getString("material"))) {
                        material = "Polimero";
                    } else {
                        throw new PersistenciaException("Material invalido");
                    }

                    orden = new SelloManual(
                            rs.getString("codigo_orden"),
                            descripcion,
                            cantidad,
                            comprador,
                            rs.getInt("cantidad_caracteres"),
                            material
                    );

                } else if (tipo.equals("AUTOMATICO")) {

                    String tamano;
                    String tinta;

                    if ("pequeño".equals(rs.getString("tamano"))) {
                        tamano = "pequeño";
                    } else if ("grande".equals(rs.getString("tamano"))) {
                        tamano = "Grande";
                    } else {
                        throw new PersistenciaException("Tamaño invalido");
                    }

                    if ("negra".equals(rs.getString("tinta"))) {
                        tinta = "Negra";
                    } else if ("color".equals(rs.getString("tinta"))) {
                        tinta = "Color";
                    } else {
                        throw new PersistenciaException("Tinta invalida");
                    }

                    orden = new SelloAutomatico(
                            rs.getString("codigo_orden"),
                            descripcion,
                            cantidad,
                            comprador,
                            tamano,
                            tinta
                    );

                } else {
                    throw new PersistenciaException("Tipo de sello invalido");
                }

                String estado = rs.getString("estado");

                if (estado.equals("Pendiente")) {
                    orden.setEstado(EstadoSolicitud.PENDIENTE);
                } else if (estado.equals("En proceso")) {
                    orden.setEstado(EstadoSolicitud.EN_PROCESO);
                } else if (estado.equals("Finalizada")) {
                    orden.setEstado(EstadoSolicitud.FINALIZADA);
                } else {
                    throw new PersistenciaException("Estado invalido");
                }

                ordenes.add(orden);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al listar ordenes: " + e.getMessage(), e
            );
        }

        return ordenes;

    }

    @Override
    public void actualizar(OrdenSello orden) {

        String sqlOrden = "UPDATE orden_sello SET "
                + "descripcion = ?, cantidad = ?, estado = ?, "
                + "codigo_comprador = ? "
                + "WHERE codigo_orden = ? AND tipo_sello = ?";

        String sqlManual = "UPDATE sello_manual SET "
                + "cantidad_caracteres = ?, material = ? "
                + "WHERE codigo_orden = ?";

        String sqlAutomatico = "UPDATE sello_automatico SET "
                + "tamano = ?, tinta = ? "
                + "WHERE codigo_orden = ?";

        String estado;
        String tipo;

        if (orden.getEstado() == EstadoSolicitud.PENDIENTE) {
            estado = "Pendiente";
        } else if (orden.getEstado() == EstadoSolicitud.EN_PROCESO) {
            estado = "En proceso";
        } else if (orden.getEstado() == EstadoSolicitud.FINALIZADA) {
            estado = "Finalizada";
        } else {
            throw new PersistenciaException("Estado invalido");
        }

        if (orden instanceof SelloManual) {
            tipo = "MANUAL";
        } else if (orden instanceof SelloAutomatico) {
            tipo = "AUTOMATICO";
        } else {
            throw new PersistenciaException("Tipo de sello invalido");
        }

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sqlOrden)) {

            conexion.setAutoCommit(false);

            try {


                ps.setString(1, orden.getDescripcion());
                ps.setInt(2, orden.getCantidadUnidades());
                ps.setString(3, estado);
                ps.setString(4, orden.getComprador().getCodigo());
                ps.setString(5, orden.getCodigo());
                ps.setString(6, tipo);

                int filas = ps.executeUpdate();

                if (filas != 1) {
                    throw new PersistenciaException(
                            "No se pudo actualizar la orden"
                    );
                }


                if (orden instanceof SelloManual) {

                    SelloManual manual = (SelloManual) orden;

                    try (PreparedStatement psManual =
                                 conexion.prepareStatement(sqlManual)) {

                        psManual.setInt(1, manual.getCaracteres());

                        if (manual.getMaterial().equals("Goma")) {
                            psManual.setString(2, "goma");
                        } else {
                            psManual.setString(2, "polímero");
                        }

                        psManual.setString(3, manual.getCodigo());

                        int filasManual = psManual.executeUpdate();

                        if (filasManual != 1) {
                            throw new PersistenciaException(
                                    "No se pudo actualizar el sello manual"
                            );
                        }
                    }

                } else if (orden instanceof SelloAutomatico) {

                    SelloAutomatico automatico = (SelloAutomatico) orden;

                    try (PreparedStatement psAutomatico =
                                 conexion.prepareStatement(sqlAutomatico)) {

                        if (automatico.getTamano().equals("pequeño")) {
                            psAutomatico.setString(1, "pequeño");
                        } else {
                            psAutomatico.setString(1, "grande");
                        }

                        if (automatico.getTinta().equals("Negra")) {
                            psAutomatico.setString(2, "negra");
                        } else {
                            psAutomatico.setString(2, "color");
                        }

                        psAutomatico.setString(3, automatico.getCodigo());

                        int filasAutomatico = psAutomatico.executeUpdate();

                        if (filasAutomatico != 1) {
                            throw new PersistenciaException(
                                    "No se pudo actualizar el sello automatico"
                            );
                        }
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al actualizar orden: " + e.getMessage(), e
            );
        }


    }

    @Override
    public void eliminar(String codigo) {

        String sqlManual = "DELETE FROM sello_manual "
                + "WHERE codigo_orden = ?";

        String sqlAutomatico = "DELETE FROM sello_automatico "
                + "WHERE codigo_orden = ?";

        String sqlOrden = "DELETE FROM orden_sello "
                + "WHERE codigo_orden = ?";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement psManual = conexion.prepareStatement(sqlManual);
             PreparedStatement psAutomatico = conexion.prepareStatement(sqlAutomatico);
             PreparedStatement psOrden = conexion.prepareStatement(sqlOrden)) {

            conexion.setAutoCommit(false);

            try {


                psManual.setString(1, codigo);
                psManual.executeUpdate();


                psAutomatico.setString(1, codigo);
                psAutomatico.executeUpdate();


                psOrden.setString(1, codigo);

                int filas = psOrden.executeUpdate();

                if (filas != 1) {
                    throw new PersistenciaException(
                            "No se pudo eliminar la orden"
                    );
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al eliminar orden: " + e.getMessage(), e
            );
        }

    }
}