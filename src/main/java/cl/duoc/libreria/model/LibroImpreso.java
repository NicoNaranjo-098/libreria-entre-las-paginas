package cl.duoc.libreria.model;

public class LibroImpreso extends PedidoLibro implements Avanzable {

    public static final String TIPO = "Libro Impreso";
    public static final String TAPA_BLANDA = "Blanda";
    public static final String TAPA_DURA = "Dura";
    public static final String FORMATO_BOLSILLO = "Bolsillo";
    public static final String FORMATO_ESTANDAR = "Estándar";

    private static final int PRECIO_BASE = 15000;
    private static final int RECARGO_TAPA_DURA = 5000;

    private String tipoTapa;
    private String formato;

    public LibroImpreso(String codigo, String titulo, String autor, int cantidadPaginas,
                        Cliente cliente, String tipoTapa, String formato) {
        super(codigo, titulo, autor, cantidadPaginas, cliente);
        setTipoTapa(tipoTapa);
        setFormato(formato);
    }

    public LibroImpreso(String codigo, String titulo, String autor, int cantidadPaginas,
                        String estado, Cliente cliente, String tipoTapa, String formato) {
        super(codigo, titulo, autor, cantidadPaginas, estado, cliente);
        setTipoTapa(tipoTapa);
        setFormato(formato);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecio() {
        if (TAPA_DURA.equals(tipoTapa)) {
            return PRECIO_BASE + RECARGO_TAPA_DURA;
        }
        return PRECIO_BASE;
    }

    @Override
    public String getDetalleEspecifico() {
        return "Tapa: " + tipoTapa + " | Formato: " + formato;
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

    public String getTipoTapa() {
        return tipoTapa;
    }

    public void setTipoTapa(String tipoTapa) {
        if (tipoTapa == null || (!TAPA_BLANDA.equals(tipoTapa.trim()) && !TAPA_DURA.equals(tipoTapa.trim()))) {
            throw new IllegalArgumentException("El tipo de tapa debe ser Blanda o Dura.");
        }
        this.tipoTapa = tipoTapa.trim();
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        if (formato == null || (!FORMATO_BOLSILLO.equals(formato.trim()) && !FORMATO_ESTANDAR.equals(formato.trim()))) {
            throw new IllegalArgumentException("El formato del libro debe ser Bolsillo o Estándar.");
        }
        this.formato = formato.trim();
    }
}