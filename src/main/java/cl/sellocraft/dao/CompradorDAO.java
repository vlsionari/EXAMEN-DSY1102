package cl.sellocraft.dao;

import cl.sellocraft.modelos.Comprador;
import java.util.List;

public interface CompradorDAO {

    void registrar(Comprador comprador);

    Comprador buscarPorCodigo(String codigo);

    List<Comprador> listar();
}
