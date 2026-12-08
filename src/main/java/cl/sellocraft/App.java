package cl.sellocraft;

import cl.sellocraft.controladores.ControladorPrincipal;
import cl.sellocraft.dao.CompradorImplDAO;
import cl.sellocraft.dao.OrdenSelloImplDAO;
import cl.sellocraft.repositorio.SelloRepositorio;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        SelloRepositorio repository = new SelloRepositorio(new OrdenSelloImplDAO(), new CompradorImplDAO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/vistas/VistaPrincipal.fxml"));
        Parent raiz = loader.load();
        ControladorPrincipal controlador = loader.getController();
        controlador.setRepository(repository);

        stage.setTitle("SelloCraft | Gestión de solicitudes");
        stage.setScene(new Scene(raiz));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
