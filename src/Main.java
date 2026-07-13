
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        Parent akar = FXMLLoader.load(getClass().getResource("view/LoginView.fxml"));

        Scene scene = new Scene(akar, 720, 460);

        stage.setTitle("SIUKT - Masuk");

        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
