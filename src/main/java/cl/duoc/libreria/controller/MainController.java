package cl.duoc.libreria.controller;

import cl.duoc.libreria.dao.PersistenciaException;
import cl.duoc.libreria.model.PedidoLibro;
import cl.duoc.libreria.repository.LibreriaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private TableView<PedidoLibro> tablaPedidos;
    @FXML private TableColumn<PedidoLibro, String> colCodigo;
    @FXML private TableColumn<PedidoLibro, String> colTipo;
    @FXML private TableColumn<PedidoLibro, String> colTitulo;
    @FXML private TableColumn<PedidoLibro, String> colCliente;
    @FXML private TableColumn<PedidoLibro, String> colEstado;
    @FXML private TableColumn<PedidoLibro, String> colPrecio;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;

    private LibreriaRepository repository;
    private final ObservableList<PedidoLibro> listaObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));

        tablaPedidos.setItems(listaObservable);
        tablaPedidos.setPlaceholder(new Label("No hay pedidos registrados para mostrar."));

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro(actual));
    }

    public void setRepository(LibreriaRepository repository) {
        this.repository = repository;
        cargarTabla();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        PedidoLibro seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un pedido de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onAvanzarEstado() {
        PedidoLibro seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un pedido de la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstadoPedido(seleccionado);
            cargarTabla();
            mostrarExito(seleccionado.obtenerResumen(true) + " avanzó al estado: " + seleccionado.getEstado() + ".");
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        PedidoLibro seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un pedido de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar el pedido seleccionado?");
        confirmacion.setContentText(seleccionado.obtenerResumen(true));

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarPedido(seleccionado);
                cargarTabla();
                mostrarExito(seleccionado.obtenerResumen() + " eliminado correctamente.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void abrirFormulario(PedidoLibro pedidoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/libreria/formulario-pedido-view.fxml"));
            Parent root = loader.load();

            FormularioPedidoController controller = loader.getController();
            controller.inicializarDatos(repository, pedidoAEditar);

            Stage ventana = new Stage();
            ventana.setTitle(pedidoAEditar == null ? "Registrar Pedido" : "Editar Pedido " + pedidoAEditar.getCodigo());
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaPedidos.getScene().getWindow());
            ventana.setResizable(false);
            ventana.showAndWait();

            if (controller.isGuardado()) {
                cargarTabla();
                mostrarExito(controller.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario de pedidos.");
        }
    }

    private void cargarTabla() {
        if (repository == null) {
            return;
        }
        try {
            repository.obtenerPedidos();
            aplicarFiltro(txtBuscar.getText());
        } catch (PersistenciaException e) {
            listaObservable.clear();
            mostrarError(e.getMessage());
        }
    }

    private void aplicarFiltro(String criterio) {
        if (repository == null) {
            return;
        }
        listaObservable.setAll(repository.buscarPedidos(criterio));
    }

    private String formatearPrecio(int precio) {
        return String.format(LOCALE_CL, "$%,d", precio);
    }

    private void mostrarExito(String texto) {
        lblMensaje.getStyleClass().setAll("mensaje-exito");
        lblMensaje.setText(texto);
    }

    private void mostrarError(String texto) {
        lblMensaje.getStyleClass().setAll("mensaje-error");
        lblMensaje.setText(texto);
    }
}