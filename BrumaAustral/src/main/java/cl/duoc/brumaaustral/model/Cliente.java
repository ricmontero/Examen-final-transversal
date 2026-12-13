package cl.duoc.brumaaustral.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) {
        this.setRut(rut);
        this.setNombreCompleto(nombreCompleto);
        this.setTelefono(telefono);
        this.setCorreo(correo);
    }

    public String getRut() { return this.rut; }
    public String getNombreCompleto() { return this.nombreCompleto; }
    public String getTelefono() { return this.telefono; }
    public String getCorreo() { return this.correo; }

    public void setRut(String nuevoRut) {
        if (nuevoRut == null || nuevoRut.trim().isEmpty()) {
            throw new IllegalArgumentException("El rut del cliente es obligatorio.");
        }
        String rutLimpio = nuevoRut.trim().toUpperCase();
        int posicionGuion = rutLimpio.indexOf("-");
        if (posicionGuion < 7 || posicionGuion > 8 || posicionGuion != rutLimpio.length() - 2) {
            throw new IllegalArgumentException("El rut debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        for (int i = 0; i < posicionGuion; i++) {
            if (!Character.isDigit(rutLimpio.charAt(i))) {
                throw new IllegalArgumentException("El rut solo puede tener numeros antes del guion.");
            }
        }
        char verificador = rutLimpio.charAt(rutLimpio.length() - 1);
        if (!Character.isDigit(verificador) && verificador != 'k') {
            throw new IllegalArgumentException("El digito verificador del rut debe ser numero o la letra k.");
        }
        this.rut = rutLimpio;
    }

    public void setNombreCompleto(String nuevoNombre) {
        if (nuevoNombre == null || nuevoNombre.trim().length() < 3 || nuevoNombre.trim().length() > 80) {
            throw new IllegalArgumentException("El nombre completo del cliente debe tener entre 3 y 80 caracteres.");
        }
        this.nombreCompleto = nuevoNombre.trim();
    }

    public void setTelefono(String nuevoTelefono) {
        if (nuevoTelefono == null || nuevoTelefono.trim().length() != 9) {
            throw new IllegalArgumentException("El telefono debe tener exactamente 9 digitos (ej: 123456789).");
        }
        String telefonoLimpio = nuevoTelefono.trim();
        for (int i = 0; i < telefonoLimpio.length(); i ++) {
            if (!Character.isDigit(telefonoLimpio.charAt(i))) {
                throw new IllegalArgumentException("El telefono solo puede contener numeros.");
            }
        }
        this.telefono = telefonoLimpio;
    }

    public void setCorreo(String nuevoCorreo) {
        if (nuevoCorreo == null || nuevoCorreo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electronico del cliente es obligatorio.");
        }
        String correoLimpio = nuevoCorreo.trim().toLowerCase();
        int posicionArroba = correoLimpio.indexOf("@");
        int posicionPunto = correoLimpio.lastIndexOf(".");
        if (correoLimpio.contains(" ") || posicionArroba < 1
        || posicionPunto < posicionArroba + 2 || posicionPunto == correoLimpio.length() - 1) {
            throw new IllegalArgumentException("El correo debe tener un formato valido (ej: nombre@correo.cl).");
        }
        this.correo = correoLimpio;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Cliente) {
            Cliente otro = (Cliente) o;
            return otro.getRut().equals(this.rut);
        }
        return false;
    }

    @Override
    public String toString() {
        return this.nombreCompleto + " (" + this.rut + ")";
    }
}
