package cl.mellplay;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import cl.mellplay.controller.MainController;

public class App extends Application {
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/mellplay/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 650);
        scene.getStylesheets().add(getClass().getResource("/cl/mellplay/view/estilos.css").toExternalForm());
        stage.setTitle("MellPlay | Servicio técnico");
        stage.setScene(scene);
        stage.show();
        ((MainController) loader.getController()).recargar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
