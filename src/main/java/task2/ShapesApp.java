package task2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

// точка входа приложения с геометрическими фигурами
public class ShapesApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // загружаем интерфейс из fxml в ресурсах
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/task2/shapes.fxml")
        );
        Parent root = loader.load();

        // создаём сцену с начальным размером окна
        Scene scene = new Scene(root, 640, 480);

        stage.setTitle("Геометрические фигуры");
        stage.setScene(scene);

        // минимальные размеры окна, чтобы холст и кнопки оставались доступными
        stage.setMinWidth(480);
        stage.setMinHeight(360);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}