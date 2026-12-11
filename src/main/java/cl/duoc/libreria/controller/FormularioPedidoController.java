package cl.duoc.libreria.controller;

import cl.duoc.libreria.dao.PersistenciaException;
import cl.duoc.libreria.model.Cliente;
import cl.duoc.libreria.model.EdicionEspecial;
import cl.duoc.libreria.model.LibroImpreso;
import cl.duoc.libreria.model.PedidoLibro;
import cl.duoc.libreria.repository.LibreriaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.List;

public class FormularioPedidoController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtPaginas;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<String> cbTipoTapa;
    @FXML private ComboBox<String> cbFormato;
    @FXML private TextField txtNumeroEdicion;
    @FXML private CheckBox chkIlustraciones;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private TextField txtClienteCodigo;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteTelefono;
    @FXML private TextField txtClienteCorreo;
    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private LibreriaRepository repository;
    private PedidoLibro pedidoEnEdicion;
    private boolean guardado = false;
    private String mensajeResultado = "";

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(LibroImpreso.TIPO, EdicionEspecial.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(
                PedidoLibro.ESTADO_SOLICITADO,
                PedidoLibro.ESTADO_ENCARGADO,
                PedidoLibro.ESTADO_RECIBIDO,
                PedidoLibro.ESTADO_ENTREGADO
        ));
        cbTipoTapa.setItems(FXCollections.observableArrayList(LibroImpreso.TAPA_BLANDA, LibroImpreso.TAPA_DURA));
        cbFormato.setItems(FXCollections.observableArrayList(LibroImpreso.FORMATO_BOLSILLO, LibroImpreso.FORMATO_ESTANDAR));

        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        chkNuevoCliente.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());

        actualizarCamposPorTipo();
        actualizarCamposCliente();
    }

    public void inicializarDatos(LibreriaRepository repository, PedidoLibro pedidoAEditar) {
        this.repository = repository;
        this.pedidoEnEdicion = pedidoAEditar;

        cargarClientes();

        if (pedidoAEditar == null) {
            lblTituloFormulario.setText("Registrar Nuevo Pedido");
            cbTipo.setValue(LibroImpreso.TIPO);
            cbEstado.setValue(PedidoLibro.ESTADO_SOLICITADO);
            cbEstado.setDisable(true);
            txtCodigo.setDisable(false);
        } else {
            lblTituloFormulario.setText("Editar Pedido " + pedidoAEditar.getCodigo());
            txtCodigo.setText(pedidoAEditar.getCodigo());
            txtCodigo.setDisable(true);
            cbTipo.setValue(pedidoAEditar.getTipo());
            txtTitulo.setText(pedidoAEditar.getTitulo());
            txtAutor.setText(pedidoAEditar.getAutor());
            txtPaginas.setText(String.valueOf(pedidoAEditar.getCantidadPaginas()));
            cbEstado.setValue(pedidoAEditar.getEstado());
            cbEstado.setDisable(false);

            if (pedidoAEditar instanceof LibroImpreso libroImpreso) {
                cbTipoTapa.setValue(libroImpreso.getTipoTapa());
                cbFormato.setValue(libroImpreso.getFormato());
            } else if (pedidoAEditar instanceof EdicionEspecial edicionEspecial) {
                txtNumeroEdicion.setText(String.valueOf(edicionEspecial.getNumeroEdicion()));
                chkIlustraciones.setSelected(edicionEspecial.isIncluyeIlustraciones());
            }

            seleccionarClienteActual(pedidoAEditar.getCliente());
        }

        actualizarCamposPorTipo();
        actualizarCamposCliente();
    }

    @FXML
    private void onGuardar() {
        lblMensaje.setText("");

        try {
            boolean esNuevoCliente = chkNuevoCliente.isSelected();
            Cliente cliente;
            if (esNuevoCliente) {
                cliente = new Cliente(
                        txtClienteCodigo.getText(),
                        txtClienteNombre.getText(),
                        txtClienteTelefono.getText(),
                        txtClienteCorreo.getText()
                );
            } else {
                cliente = cbCliente.getValue();
                if (cliente == null) {
                    throw new IllegalArgumentException("Seleccione un cliente registrado o marque la opción para crear uno nuevo.");
                }
            }

            PedidoLibro pedido = construirPedidoDesdeFormulario(cliente);

            if (esNuevoCliente) {
                repository.registrarCliente(cliente);
                cargarClientes();
                seleccionarClienteActual(cliente);
                chkNuevoCliente.setSelected(false);
            }

            if (pedidoEnEdicion == null) {
                repository.registrarPedido(pedido);
                mensajeResultado = pedido.obtenerResumen(true) + " registrado correctamente.";
            } else {
                pedido.setId(pedidoEnEdicion.getId());
                repository.actualizarPedido(pedido);
                mensajeResultado = pedido.obtenerResumen(true) + " actualizado correctamente.";
            }

            guardado = true;
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = repository.obtenerClientes();
            cbCliente.setItems(FXCollections.observableArrayList(clientes));
            if (clientes.isEmpty() && pedidoEnEdicion == null) {
                chkNuevoCliente.setSelected(true);
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarClienteActual(Cliente clienteBuscado) {
        if (clienteBuscado == null) {
            return;
        }
        for (Cliente c : cbCliente.getItems()) {
            if (c.getId() == clienteBuscado.getId()) {
                cbCliente.setValue(c);
                return;
            }
        }
    }

    private PedidoLibro construirPedidoDesdeFormulario(Cliente cliente) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de libro.");
        }

        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        String autor = txtAutor.getText();
        int paginas = leerEntero(txtPaginas.getText(), "La cantidad de páginas debe ser un número entero entre 1 y 2000.");
        String estado = pedidoEnEdicion == null ? PedidoLibro.ESTADO_SOLICITADO : cbEstado.getValue();

        if (LibroImpreso.TIPO.equals(tipo)) {
            return new LibroImpreso(
                    codigo,
                    titulo,
                    autor,
                    paginas,
                    estado,
                    cliente,
                    cbTipoTapa.getValue(),
                    cbFormato.getValue()
            );
        }

        int numeroEdicion = leerEntero(txtNumeroEdicion.getText(), "El número de edición debe ser un número entero entre 1 y 1000.");
        return new EdicionEspecial(
                codigo,
                titulo,
                autor,
                paginas,
                estado,
                cliente,
                numeroEdicion,
                chkIlustraciones.isSelected()
        );
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esImpreso = LibroImpreso.TIPO.equals(tipo);
        boolean esEspecial = EdicionEspecial.TIPO.equals(tipo);

        cbTipoTapa.setDisable(!esImpreso);
        cbFormato.setDisable(!esImpreso);
        if (!esImpreso) {
            cbTipoTapa.setValue(null);
            cbFormato.setValue(null);
        }

        txtNumeroEdicion.setDisable(!esEspecial);
        chkIlustraciones.setDisable(!esEspecial);
        if (!esEspecial) {
            txtNumeroEdicion.clear();
            chkIlustraciones.setSelected(false);
        }
    }

    private void actualizarCamposCliente() {
        boolean crearNuevo = chkNuevoCliente.isSelected();
        cbCliente.setDisable(crearNuevo);

        txtClienteCodigo.setDisable(!crearNuevo);
        txtClienteNombre.setDisable(!crearNuevo);
        txtClienteTelefono.setDisable(!crearNuevo);
        txtClienteCorreo.setDisable(!crearNuevo);

        if (!crearNuevo) {
            txtClienteCodigo.clear();
            txtClienteNombre.clear();
            txtClienteTelefono.clear();
            txtClienteCorreo.clear();
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarError(String texto) {
        lblMensaje.getStyleClass().setAll("mensaje-error");
        lblMensaje.setText(texto);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}