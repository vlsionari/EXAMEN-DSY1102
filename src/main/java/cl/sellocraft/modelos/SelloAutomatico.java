package cl.sellocraft.modelos;

public class SelloAutomatico extends OrdenSello {

    private String tamano;
    private String tinta;

    public SelloAutomatico(String codigo, String descripcion, int cantidadUnidades, Comprador comprador, String tamano, String tinta) {
        super(codigo, descripcion, cantidadUnidades, comprador);
        setTamano(tamano);
        setTinta(tinta);
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano==null || (!tamano.equals("pequeño") &&
                !tamano.equals("Grande"))){
            throw new IllegalArgumentException(
                    "Seleccione Tamaño pequeño o grande");
        }
        this.tamano = tamano;
    }

    public String getTinta() {
        return tinta;
    }

    public void setTinta(String tinta) {
        if (tinta==null || (!tinta.equals("Negra") &&
                !tinta.equals("Color"))){
            throw new IllegalArgumentException(
                    "Seleccione Tinta negra o a color");
        }
        this.tinta = tinta;
    }

    @Override
    public int calcularValor() {
        int tarifa;
        int recargo;
        if (tamano.equals("pequeño")){
            tarifa=2000;
        }else {
            tarifa=3500;
        }

        if(tinta.equals("Color")){
            recargo=500;
        }else {
            recargo=0;
        }
        return getCantidadUnidades()*(tarifa+recargo);
    }

    @Override
    public String obtenerResumen() {
        return "codigo: " + getCodigo()+
                "Descripcion: " + getDescripcion()+
                "Cantidad: " + getCantidadUnidades()+
                "Tamaño: " + getTamano()+
                "Tinta: " + getTinta()+
                "Valor Total: $" + calcularValor();
    }
}
