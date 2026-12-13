package cl.duoc.brumaaustral.model;

public class PedidoMolido extends Pedido {
    public static final String[] MOLIENDAS = {"Espresso", "Filtrado", "Prensa francesa", "Moka"};

    private int bolsas;
    private String molienda;

    public PedidoMolido(String codigo, String variedad, String origen, int intensidad, Cliente cliente,
                        int bolsas, String molienda) {
        super(codigo, variedad, origen, intensidad, cliente);
        this.setBolsas(bolsas);
        this.setMolienda(molienda);
    }

    public PedidoMolido(String codigo, String variedad, String origen, int intensidad, String estado,
                        Cliente cliente, int bolsas, String molienda) {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        this.setBolsas(bolsas);
        this.setMolienda(molienda);
    }

    public int getBolsas() { return this.bolsas; }
    public String getMolienda() { return this.molienda; }

    public void setBolsas(int nuevasBolsas) {
        validarRango(nuevasBolsas, 1, 20, "La cantidad de bolsas");
        this.bolsas=nuevasBolsas;
    }

    public void setMolienda(String nuevaMolienda) {
        if (!estaEnLista(nuevaMolienda, MOLIENDAS)) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de molienda (Espresso, Filtrado, Prensa francesa o Moka).");
        }
        this.molienda = nuevaMolienda;
    }

    @Override
    public String getTipo() {
        return "Molido";
    }

    @Override
    public int calcularPrecio() {
        int precioPorBolsa = 8500;
        if (this.molienda.equals("Espresso")) {
            precioPorBolsa = precioPorBolsa + 1200;
        } else if (this.molienda.equals("Moka")) {
            precioPorBolsa = precioPorBolsa + 600;
        }
        return precioPorBolsa * this.bolsas;
    }

    @Override
    public int calcularMinutosPreparacion() {
        int minutos = 8 + this.bolsas * 3;
        if (this.molienda.equals("Espresso")) {
            minutos = minutos + 4;
        }
        return minutos;
    }

    @Override
    public String generarEtiqueta() {
        return this.getEtiquetaBase() + " | " + this.bolsas + " bolsas(s) de 250 g, molienda " + this.molienda.toLowerCase()
                + " | Preparacion estimada: " + this.calcularMinutosPreparacion() + " min";
    }
}
