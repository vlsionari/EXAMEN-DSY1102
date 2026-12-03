package cl.sellocraft.modelos;

public class SelloManual extends OrdenSello  {

    private int caracteres;
    private String material;

    public SelloManual(String codigo, String descripcion, int cantidadUnidades, Comprador comprador, int caracteres, String material) {
        super(codigo, descripcion, cantidadUnidades, comprador);
        setCaracteres(caracteres);
        setMaterial(material);
    }

    public int getCaracteres() {
        return caracteres;
    }

    public void setCaracteres(int caracteres) {
        if (caracteres < 1 || caracteres > 500) {
            throw new IllegalArgumentException(
                    "Los caracteres deben estar entre 1 y 500."
            );
        }
        this.caracteres = caracteres;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material==null || (!material.equals("Goma") &&
                !material.equals("Polimero"))){
            throw new IllegalArgumentException(
                    "Seleccione Goma o Polimero"
            );
        }
        this.material = material;
    }




    @Override
    public int calcularValor() {

        int tarifa;
        if(material.equals("Goma")){
            tarifa=50;
        }else {
            tarifa=150;
        }

        return getCantidadUnidades()*caracteres*tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Codigo: "+ getCodigo()+
                " Descripcion: "+getDescripcion()+
                " Material: " + material+
                " Cantidad: "+ getCantidadUnidades()+
                " Caracteres: "+ getCaracteres()+
                " Valor total: $"+ calcularValor();
    }
}
