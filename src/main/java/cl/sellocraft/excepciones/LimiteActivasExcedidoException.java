package cl.sellocraft.excepciones;

public class LimiteActivasExcedidoException extends RuntimeException {
    public LimiteActivasExcedidoException(String tipo, int maximo) {
        super("No se puede registrar: ya existen " + maximo + " solicitudes activas de " + tipo + ".");
    }
}
