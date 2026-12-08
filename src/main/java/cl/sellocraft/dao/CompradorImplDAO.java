package cl.sellocraft.dao;

import cl.sellocraft.excepciones.PersistenciaException;
import cl.sellocraft.dao.CompradorDAO;
import cl.sellocraft.modelos.Comprador;
import cl.sellocraft.persistencia.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CompradorImplDAO implements CompradorDAO{
    @Override
    public void registrar(Comprador comprador) {

        String sql= "INSERT INTO comprador "
                + "(codigo_comprador,nombre,correo) "
                + "VALUES (?,?,?)";

        try (Connection conexion= ConexionDB.obtenerConexion();
             PreparedStatement ps= conexion.prepareStatement(sql)){

            ps.setString(1, comprador.getCodigo());
            ps.setString(2, comprador.getNombre());
            ps.setString(3, comprador.getCorreo());

            int filas= ps.executeUpdate();

            if (filas !=1){
                throw new PersistenciaException(
                        "No se pudo registrar el comprador"
                );
            }
        }catch (SQLException e){
            throw new PersistenciaException(
                    "Error al registrar comprador: "+ e.getMessage(),e
            );
        }

    }

    @Override
    public Comprador buscarPorCodigo(String codigo) {

        String sql= "SELECT codigo_comprador,nombre,correo "
                + "FROM comprador WHERE codigo_comprador = ?";

        try(Connection conexion= ConexionDB.obtenerConexion();
            PreparedStatement ps= conexion.prepareStatement(sql)){

            ps.setString(1,codigo);

            try(ResultSet rs= ps.executeQuery()){
                if (rs.next()){
                    return new Comprador(
                            rs.getString("codigo_comprador"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
                return null;
            }
        }catch (SQLException e){
            throw new PersistenciaException(
                    "Error al buscar comprador: "+e.getMessage(),e
            );
        }
    }

    @Override
    public List<Comprador> listar() {
        List<Comprador> compradores= new ArrayList<>();

        String sql= "SELECT codigo_comprador, nombre, correo "
                + "FROM comprador";

        try(Connection conexion= ConexionDB.obtenerConexion();
            PreparedStatement ps= conexion.prepareStatement(sql);
            ResultSet rs= ps.executeQuery()){

            while (rs.next()){

                Comprador comprador = new Comprador(
                        rs.getString("codigo_comprador"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );

                compradores.add(comprador);
            }
        }catch (SQLException e){
            throw new PersistenciaException(
                    "Error al listar compradores: "+ e.getMessage(),e
            );
        }

        return compradores;
    }
}
