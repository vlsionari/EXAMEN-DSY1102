package cl.sellocraft.repositorio;

import cl.sellocraft.dao.CompradorDAO;
import cl.sellocraft.dao.OrdenSelloDAO;
import cl.sellocraft.excepciones.CodigoDuplicadoException;
import cl.sellocraft.excepciones.LimiteActivasExcedidoException;
import cl.sellocraft.excepciones.PersistenciaException;
import cl.sellocraft.modelos.Comprador;
import cl.sellocraft.modelos.EstadoSolicitud;
import cl.sellocraft.modelos.OrdenSello;
import cl.sellocraft.modelos.SelloManual;

import java.util.ArrayList;
import java.util.List;


public class SelloRepositorio {
    private static final int MAX_MANUALES = 10;
    private static final int MAX_AUTOMATICOS = 8;

    private final OrdenSelloDAO ordenDAO;
    private final CompradorDAO compradorDAO;

    public SelloRepositorio(OrdenSelloDAO ordenDAO, CompradorDAO compradorDAO) {
        this.ordenDAO = ordenDAO;
        this.compradorDAO = compradorDAO;
    }

    public List<OrdenSello> listar() {
        return ordenDAO.listar();
    }

    public List<Comprador> listarCompradores() {
        return compradorDAO.listar();
    }

    public OrdenSello buscar(String codigo) {
        return ordenDAO.buscarPorCodigo(codigo);
    }

    public List<OrdenSello> buscar(Comprador comprador) {
        List<OrdenSello> resultado = new ArrayList<>();
        for (OrdenSello o : ordenDAO.listar()) {
            if (o.getComprador().getCodigo().equals(comprador.getCodigo())) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public void registrar(OrdenSello orden, boolean compradorNuevo) {
        if (ordenDAO.buscarPorCodigo(orden.getCodigo()) != null) {
            throw new CodigoDuplicadoException(orden.getCodigo());
        }

        Comprador comprador = orden.getComprador();
        boolean compradorExiste = compradorDAO.buscarPorCodigo(comprador.getCodigo()) != null;
        if (compradorNuevo && compradorExiste) {
            throw new CodigoDuplicadoException(comprador.getCodigo());
        }
        if (!compradorNuevo && !compradorExiste) {
            throw new PersistenciaException("El comprador " + comprador.getCodigo() + " no existe.");
        }

        if (orden.getEstado() != EstadoSolicitud.FINALIZADA) {
            validarLimite(orden);
        }

        if (compradorNuevo) {
            compradorDAO.registrar(comprador);
        }
        ordenDAO.registrar(orden);
    }

    public void actualizar(OrdenSello orden) {
        OrdenSello original = ordenDAO.buscarPorCodigo(orden.getCodigo());
        if (original == null) {
            throw new PersistenciaException("La solicitud " + orden.getCodigo() + " ya no existe.");
        }
        if (original.getEstado() == EstadoSolicitud.FINALIZADA
                && orden.getEstado() != EstadoSolicitud.FINALIZADA) {
            validarLimite(orden);
        }
        ordenDAO.actualizar(orden);
    }

    public void eliminar(String codigo) {
        ordenDAO.eliminar(codigo);
    }

    private void validarLimite(OrdenSello nueva) {
        boolean esManual = nueva instanceof SelloManual;
        int activas = 0;
        for (OrdenSello o : ordenDAO.listar()) {
            boolean mismoTipo = (o instanceof SelloManual) == esManual;
            if (mismoTipo && o.getEstado() != EstadoSolicitud.FINALIZADA) {
                activas++;
            }
        }
        int maximo = esManual ? MAX_MANUALES : MAX_AUTOMATICOS;
        if (activas >= maximo) {
            throw new LimiteActivasExcedidoException(esManual ? "SelloManual" : "SelloAutomatico", maximo);
        }
    }
}
