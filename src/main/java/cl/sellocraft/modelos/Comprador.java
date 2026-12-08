package cl.sellocraft.modelos;

public class Comprador {
    private final String codigo;
    private String nombre;
    private String correo;

    public Comprador(String codigo, String nombre, String correo) {

        if (codigo== null || !codigo.matches("ENT-\\d{4}")){
            throw new IllegalArgumentException("Codigo debe tener un formato de ENT-0001.");
        }

        if (nombre== null || nombre.isBlank()){
            throw new IllegalArgumentException("Nombre no puede estar vacio.");
        }

        if (correo == null || !correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException(
                    "Ingrese un formato de correo valido"
            );
        }



        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getCodigo() {
        return codigo;
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre== null || nombre.isBlank()){
            throw new IllegalArgumentException(
                    "Nombre no puede estar vacio"
            );
        }
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException(
                    "El correo no tiene un formato valido."
            );
        }
        this.correo = correo;
    }
    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}

