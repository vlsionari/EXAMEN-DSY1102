package cl.sellocraft.modelos;

public enum EstadoSolicitud {

    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String texto;

    EstadoSolicitud(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
