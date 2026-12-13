package cl.duoc.brumaaustral.model;

public class PedidoCapsulas extends Pedido {
    public static final String[] COMPATIBILIDADES = {"Nespresso", "Dolce Gusto", "Compostable Pro"};

    private int cajas;
    private String compatibilidad;

    public PedidoCapsulas(String codigo, String variedad, String origen, int intensidad, Cliente cliente,
                          int cajas, String compatibilidad) {
        super(codigo, variedad, origen, intensidad, cliente);
        this.setCajas(cajas);
        this.setCompatibilidad(compatibilidad);
    }

    public PedidoCapsulas(String codigo, String variedad, String origen, int intensidad, String estado,
                          Cliente cliente, int cajas, String compatibilidad) {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        this.setCajas(cajas);
        this.setCompatibilidad(compatibilidad);
    }

    public int getCajas() { return this.cajas; }
    public String getCompatibilidad() { return this.compatibilidad; }

    public void setCajas(int nuevasCajas) {
        validarRango(nuevasCajas,1, 15, "La cantidad de cajas");
        this.cajas=nuevasCajas;
    }

    public void setCompatibilidad(String nuevaCompatibilidad) {
        if (!estaEnLista(nuevaCompatibilidad, COMPATIBILIDADES)) {
            throw new IllegalArgumentException("Debe seleccionar una compatibilidad (Nespresso, Dolce Gusto o Compostable pro).");
        }
        this.compatibilidad = nuevaCompatibilidad;
    }

    @Override
    public String getTipo() {
        return "Cápsulas";
    }

    @Override
    public int calcularPrecio() {
        int precioPorCaja = 6200;
        if (this.compatibilidad.equals("Compostable Pro")) {
            precioPorCaja = precioPorCaja + 1800;
        } else if (this.compatibilidad.equals("Dolce Gusto")) {
            precioPorCaja = precioPorCaja + 900;
        }
        return precioPorCaja * this.cajas;
    }

    @Override
    public int calcularMinutosPreparacion() {
        int minutos = 5 + this.cajas * 4;
        if (this.compatibilidad.equals("Compostable Pro")) {
            minutos = minutos + 6;
        }
        return minutos;
    }

    @Override
    public String generarEtiqueta() {
        return this.getEtiquetaBase() + " | " + this.cajas + " caja(s) de 10 cápsulas " + this.compatibilidad
                + " | Preparacion estimada: " + this.calcularMinutosPreparacion() + " min";
    }
}
