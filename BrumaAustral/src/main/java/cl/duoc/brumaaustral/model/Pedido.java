package cl.duoc.brumaaustral.model;

public abstract class Pedido implements IPreparable {
    public static final String[] ORIGENES = {"Colombia", "Brasil", "Etiopía", "Perú", "Guatemala"};
    public static final String[] ESTADOS = {"Recibido", "En preparación", "Listo", "Entregado"};

    private String codigo;
    private String variedad;
    private String origen;
    private int intensidad;
    private String estado;
    private Cliente cliente;

    public Pedido(String codigo, String variedad, String origen, int intensidad, Cliente cliente) {
        this(codigo, variedad, origen, intensidad, ESTADOS[0], cliente);
    }

    public Pedido(String codigo, String variedad, String origen, int intensidad, String estado,Cliente cliente) {
        this.setCodigo(codigo);
        this.setVariedad(variedad);
        this.setOrigen(origen);
        this.setIntensidad(intensidad);
        this.setEstado(estado);
        this.setCliente(cliente);
    }

    public String getCodigo() { return this.codigo; }
    public String getVariedad() { return this.variedad; }
    public String getOrigen() { return this.origen; }
    public int getIntensidad() { return this.intensidad; }
    public String getEstado() { return this.estado; }
    public Cliente getCliente() { return this.cliente; }

    private void setCodigo(String nuevoCodigo) {
        if (nuevoCodigo == null || nuevoCodigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo del pedido es obligatorio.");
        }
        String codigoLimpio = nuevoCodigo.trim().toUpperCase();
        if (codigoLimpio.length() != 8 || !codigoLimpio.startsWith("CAF-")) {
            throw new IllegalArgumentException("El codigo debe tener el formato CAF- seguido de 4 digitos (ej: CAF-1001).");
        }
        for (int i = 4; i < codigoLimpio.length(); i++) {
            if (!Character.isDigit(codigoLimpio.charAt(i))) {
                throw new IllegalArgumentException("Despues de CAF- el codigo solo puede tener 4 digitos (ej: CAF-1001).");
            }
        }
        this.codigo = codigoLimpio;
    }

    public void setVariedad(String nuevaVariedad) {
        validarRango(nuevaVariedad, 3, 60, "El nombre de la variedad");
        this.variedad = nuevaVariedad.trim();
    }

    public void setOrigen(String nuevoOrigen) {
        if (!estaEnLista(nuevoOrigen, ORIGENES)) {
            throw new IllegalArgumentException("Debe seleccionar un origen valido(Colombia, Brasil, Etiopia, Peru o Guatemala).");
        }
        this.origen = nuevoOrigen;
    }

    public void setIntensidad(int nuevaIntensidad) {
        validarRango(nuevaIntensidad, 1, 10, "La intensidad");
        this.intensidad = nuevaIntensidad;
    }

    public void setEstado(String nuevoEstado) {
        if (!estaEnLista(nuevoEstado, ESTADOS)) {
            throw new IllegalArgumentException("Debe seleccionar un estado valido.");
        }
        this.estado = nuevoEstado;
    }

    public void setCliente(Cliente nuevoCliente) {
        if (nuevoCliente == null) {
            throw new IllegalArgumentException("Debe seleccionar o registrar un cliente para el pedido.");
        }
        this.cliente = nuevoCliente;
    }

    protected static boolean estaEnLista(String valor, String[] lista) {
        if (valor == null) {
            return false;
        }
        for (String opcion : lista) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    protected static void validarRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
    }

    protected static void validarRango(String texto, int minimo, int maximo, String campo) {
        if (texto == null || texto.trim().length() < minimo || texto.trim().length() > maximo) {
            throw new IllegalArgumentException(campo + " debe tener entre " + minimo + " y " + maximo + " caracteres.");
        }
    }

    protected String getEtiquetaBase() {
        return this.codigo + " | " + this.getTipo() + " | " + this.variedad + " (" + this.origen
                + ") | Intensidad " + this.intensidad + "/10";
    }

    public abstract String getTipo();

    public abstract int calcularPrecio();

    @Override
    public boolean equals(Object o) {
        if (o instanceof Pedido) {
            Pedido otro = (Pedido) o;
            return otro.getCodigo().equals(this.codigo);
        }
        return false;
    }

    @Override
    public String toString() {
        return this.codigo + " - " + this.getTipo() + " - " + this.variedad + " - $" + this.calcularPrecio();
    }
}
