package cl.duoc.brumaaustral.model;

public class PedidoGrano extends Pedido {
    public static final String[] TUESTES = {"Claro", "Medio", "Oscuro"};

    private int gramos;
    private String tueste;

    public PedidoGrano(String codigo, String variedad, String origen, int intensidad, Cliente cliente,
                       int gramos, String tueste) {
        super(codigo, variedad, origen, intensidad, cliente);
        this.setGramos(gramos);
        this.setTueste(tueste);
    }

    public PedidoGrano(String codigo, String variedad, String origen, int intensidad, String estado,
                       Cliente cliente, int gramos, String tueste) {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        this.setGramos(gramos);
        this.setTueste(tueste);
    }

    public int getGramos() { return this.gramos; }
    public String getTueste() { return this.tueste; }

    public void setGramos(int nuevoGramos) {
        validarRango(nuevoGramos, 250, 5000, "El peso en gramos");
        this.gramos = nuevoGramos;
    }

    public void setTueste(String nuevoTueste) {
        if (!estaEnLista(nuevoTueste, TUESTES)) {
            throw new IllegalArgumentException("Debe seleccionar un nivel de tueste (Claro, Medio u Oscuro).");
        }
        this.tueste = nuevoTueste;
    }

    @Override
    public String getTipo() {
        return "Grano" ;
    }

    @Override
    public int calcularPrecio() {
        int precio = this.gramos * 32;
        if (this.tueste.equals("Oscuro")) {
            precio = precio + 1500;
        } else if (this.tueste.equals("Claro")) {
            precio = precio + 1000;
        }
        return precio;
    }

    @Override
    public int calcularMinutosPreparacion() {
        int minutos = 10 + (this.gramos / 250) * 2;
        if (this.tueste.equals("Oscuro")) {
            minutos = minutos + 5;
        }
        return minutos;
    }

    @Override
    public String generarEtiqueta() {
        return this.getEtiquetaBase() + " | " + this.gramos + " g, tueste " + this.tueste.toLowerCase()
                + " | Preparacion estimada: " + this.calcularMinutosPreparacion() + " min ";
    }
}
