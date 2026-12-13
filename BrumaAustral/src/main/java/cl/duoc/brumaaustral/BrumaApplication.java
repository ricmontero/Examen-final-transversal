package cl.duoc.brumaaustral;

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

        stage.setTitle("Bruma Austral - Gestion de pedidos");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
