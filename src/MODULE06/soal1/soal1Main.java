package MODULE06.soal1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class soal1Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                soal1Main.class.getResource("/MODULE06/soal1/mahasiswa-view.fxml"));

        Scene scene = new Scene(loader.load());

        stage.setTitle("PRAKTIKUM 6");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}