package cl.duoc.libreria.model;

public abstract class PedidoLibro {

    public static final String ESTADO_SOLICITADO = "Solicitado";
    public static final String ESTADO_ENCARGADO = "Encargado";
    public static final String ESTADO_RECIBIDO = "Recibido";
    public static final String ESTADO_ENTREGADO = "Entregado";

    private int id;
    private final String codigo;
    private String titulo;
    private String autor;
    private int cantidadPaginas;
    private String estado;
    private Cliente cliente;

    public PedidoLibro(String codigo, String titulo, String autor, int cantidadPaginas, Cliente cliente) {
        this(codigo, titulo, autor, cantidadPaginas, ESTADO_SOLICITADO, cliente);
    }

    public PedidoLibro(String codigo, String titulo, String autor, int cantidadPaginas, String estado, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        setTitulo(titulo);
        setAutor(autor);
        setCantidadPaginas(cantidadPaginas);
        setEstado(estado);
        setCliente(cliente);
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del pedido no puede estar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.startsWith("LIB-") || limpio.length() != 8) {
            throw new IllegalArgumentException("El código debe tener el formato LIB-XXXX (ejemplo: LIB-0001).");
        }
        for (int i = 4; i < 8; i++) {
            char c = limpio.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("Los últimos 4 caracteres del código deben ser números (ejemplo: LIB-0001).");
            }
        }
        return limpio;
    }

    public abstract String getTipo();

    public abstract int calcularPrecio();

    public abstract String getDetalleEspecifico();

    public String obtenerResumen() {
        return getTipo() + " [" + codigo + "] \"" + titulo + "\"";
    }

    public String obtenerResumen(boolean incluirCliente) {
        if (incluirCliente && cliente != null) {
            return obtenerResumen() + " - Cliente: " + cliente.getNombre();
        }
        return obtenerResumen();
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

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título del libro no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("El autor del libro no puede estar vacío.");
        }
        this.autor = autor.trim();
    }

    public int getCantidadPaginas() {
        return cantidadPaginas;
    }

    public void setCantidadPaginas(int cantidadPaginas) {
        if (cantidadPaginas < 1 || cantidadPaginas > 2000) {
            throw new IllegalArgumentException("La cantidad de páginas debe estar entre 1 y 2000.");
        }
        this.cantidadPaginas = cantidadPaginas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un estado válido.");
        }
        String limpio = estado.trim();
        if (!ESTADO_SOLICITADO.equals(limpio)
                && !ESTADO_ENCARGADO.equals(limpio)
                && !ESTADO_RECIBIDO.equals(limpio)
                && !ESTADO_ENTREGADO.equals(limpio)) {
            throw new IllegalArgumentException("Estado no válido. Use: Solicitado, Encargado, Recibido o Entregado.");
        }
        this.estado = limpio;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente al pedido.");
        }
        this.cliente = cliente;
    }
}