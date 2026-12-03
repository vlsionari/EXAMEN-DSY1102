package cl.sellocraft.modelos;

public abstract class OrdenSello implements Resumible{

    private final String codigo;
    private String descripcion;
    private int cantidadUnidades;
    private EstadoSolicitud estado;
    private Comprador comprador;

    public OrdenSello(String codigo, String descripcion, int cantidadUnidades, Comprador comprador) {
        if (codigo == null || !codigo.matches("SEL-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El codigo debe tener formato SEL-0001."
            );
        }


        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException(
                    "La descripcion no puede estar vacia."
            );
        }


        if (cantidadUnidades < 1 || cantidadUnidades > 100) {
            throw new IllegalArgumentException(
                    "La cantidad debe estar entre 1 y 100."
            );
        }

        if (comprador == null) {
            throw new IllegalArgumentException(
                    "Debe ingresar un comprador."
            );
        }


        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadUnidades = cantidadUnidades;
        this.estado = EstadoSolicitud.PENDIENTE;
        this.comprador = comprador;

    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException(
                    "La descripcion no puede estar vacia."
            );
        }
        this.descripcion = descripcion;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public void setCantidadUnidades(int cantidadUnidades) {
        if (cantidadUnidades < 1 || cantidadUnidades > 100) {
            throw new IllegalArgumentException(
                    "La cantidad debe estar entre 1 y 100."
            );
        }
        this.cantidadUnidades = cantidadUnidades;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        if (estado== null){
            throw new IllegalArgumentException(
                    "El estado no puede ser nulo"
            );
        }
        this.estado = estado;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) {
        if (comprador == null) {
            throw new IllegalArgumentException(
                    "Debe ingresar un comprador."
            );
        }
        this.comprador = comprador;
    }

    public abstract int calcularValor();
}
