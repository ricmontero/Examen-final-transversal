package cl.duoc.brumaaustral;

import cl.duoc.brumaaustral.controller.MainController;
import cl.duoc.brumaaustral.dao.ClienteDAO;
import cl.duoc.brumaaustral.dao.PedidoDAO;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class BrumaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(BrumaApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900,600);

        PedidoRepository repository = new PedidoRepository(new PedidoDAO(), new ClienteDAO());
        MainController controller = fxmlLoader.getController();
        controller.setRepository(repository);
        stage.setTitle("Bruma Austral - Gestion de pedidos");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
