package cl.sellocraft.modelos;

public class Comprador {
    private String codigo;
    private String nombre;
    private String correo;

    public Comprador(String codigo, String nombre, String correo) {

        if (codigo== null || codigo.isEmpty()){
            throw new IllegalArgumentException("Codigo no puede estar vacio.");
        }

        if (nombre== null || nombre.isEmpty()){
            throw new IllegalArgumentException("Nombre no puede estar vacio.");
        }

        if (correo== null || correo.isEmpty()){
            throw new IllegalArgumentException("Correo no puede estar vacio.");
        }





        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}

