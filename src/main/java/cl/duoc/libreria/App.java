package cl.duoc.libreria;

import cl.duoc.libreria.controller.MainController;
import cl.duoc.libreria.dao.ClienteDAO;
import cl.duoc.libreria.dao.ClienteDAOImpl;
import cl.duoc.libreria.dao.PedidoDAO;
import cl.duoc.libreria.dao.PedidoDAOImpl;
import cl.duoc.libreria.repository.LibreriaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        PedidoDAO pedidoDAO = new PedidoDAOImpl();
        ClienteDAO clienteDAO = new ClienteDAOImpl();
        LibreriaRepository repository = new LibreriaRepository(pedidoDAO, clienteDAO);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/libreria/main-view.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.setRepository(repository);

        Scene scene = new Scene(root, 960, 580);
        stage.setTitle("Librería entre las Páginas - Gestión de Pedidos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}