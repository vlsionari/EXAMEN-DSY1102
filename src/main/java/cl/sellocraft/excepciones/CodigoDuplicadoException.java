package cl.sellocraft.excepciones;

public class CodigoDuplicadoException extends RuntimeException {
    public CodigoDuplicadoException(String codigo) {
        super("El código " + codigo + " ya está registrado.");
    }
}
