package cl.sellocraft.dao;

import cl.sellocraft.modelos.OrdenSello;
import java.util.List;

public interface OrdenSelloDAO {

    void registrar(OrdenSello orden);

    OrdenSello buscarPorCodigo(String codigo);

    List<OrdenSello> listar ();

    void actualizar(OrdenSello orden);

    void eliminar(String codigo);

}
