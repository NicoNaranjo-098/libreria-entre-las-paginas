package cl.duoc.libreria.model;

public class EdicionEspecial extends PedidoLibro implements Avanzable {

    public static final String TIPO = "Edición Especial";

    private static final int PRECIO_BASE = 25000;
    private static final int RECARGO_ILUSTRACIONES = 10000;

    private int numeroEdicion;
    private boolean incluyeIlustraciones;

    public EdicionEspecial(String codigo, String titulo, String autor, int cantidadPaginas,
                           Cliente cliente, int numeroEdicion, boolean incluyeIlustraciones) {
        super(codigo, titulo, autor, cantidadPaginas, cliente);
        setNumeroEdicion(numeroEdicion);
        setIncluyeIlustraciones(incluyeIlustraciones);
    }

    public EdicionEspecial(String codigo, String titulo, String autor, int cantidadPaginas,
                           String estado, Cliente cliente, int numeroEdicion, boolean incluyeIlustraciones) {
        super(codigo, titulo, autor, cantidadPaginas, estado, cliente);
        setNumeroEdicion(numeroEdicion);
        setIncluyeIlustraciones(incluyeIlustraciones);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecio() {
        if (incluyeIlustraciones) {
            return PRECIO_BASE + RECARGO_ILUSTRACIONES;
        }
        return PRECIO_BASE;
    }

    @Override
    public String getDetalleEspecifico() {
        return "Edición N° " + numeroEdicion + " | Ilustraciones: " + (incluyeIlustraciones ? "Sí" : "No");
    }

    @Override
    public void avanzarEstado() {
        switch (getEstado()) {
            case ESTADO_SOLICITADO:
                setEstado(ESTADO_ENCARGADO);
                break;
            case ESTADO_ENCARGADO:
                setEstado(ESTADO_RECIBIDO);
                break;
            case ESTADO_RECIBIDO:
                setEstado(ESTADO_ENTREGADO);
                break;
            default:
                throw new IllegalStateException("El pedido ya se encuentra en el último estado (Entregado).");
        }
    }

    @Override
    public boolean puedeAvanzar() {
        return !ESTADO_ENTREGADO.equals(getEstado());
    }

    public int getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(int numeroEdicion) {
        if (numeroEdicion < 1 || numeroEdicion > 1000) {
            throw new IllegalArgumentException("El número de edición debe estar entre 1 y 1000.");
        }
        this.numeroEdicion = numeroEdicion;
    }

    public boolean isIncluyeIlustraciones() {
        return incluyeIlustraciones;
    }

    public void setIncluyeIlustraciones(boolean incluyeIlustraciones) {
        this.incluyeIlustraciones = incluyeIlustraciones;
    }
}