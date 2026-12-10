package cl.duoc.libreria.model;

public class Cliente {

    private int id;
    private String codigo;
    private String nombre;
    private String telefono;
    private String correo;

    public Cliente(String codigo, String nombre, String telefono, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del cliente no puede estar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (limpio.length() > 20) {
            throw new IllegalArgumentException("El código del cliente no puede superar los 20 caracteres.");
        }
        this.codigo = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono del cliente no puede estar vacío.");
        }
        String limpio = telefono.trim();
        if (limpio.length() != 9) {
            throw new IllegalArgumentException("El teléfono del cliente debe tener exactamente 9 dígitos.");
        }
        for (int i = 0; i < limpio.length(); i++) {
            char c = limpio.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("El teléfono del cliente solo debe contener números (9 dígitos).");
            }
        }
        this.telefono = limpio;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electrónico del cliente no puede estar vacío.");
        }
        String limpio = correo.trim();
        if (!limpio.contains("@") || !limpio.contains(".")) {
            throw new IllegalArgumentException("El correo electrónico del cliente debe tener un formato válido (ejemplo: nombre@correo.cl).");
        }
        this.correo = limpio;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}