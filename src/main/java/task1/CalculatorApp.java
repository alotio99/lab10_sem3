package task1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

// точка входа приложения-калькулятора
public class CalculatorApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // загружаем интерфейс из fxml
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/task1/calculator.fxml")
        );
        Parent root = loader.load();

        // получаем контроллер, чтобы повесить на сцену обработку клавиатуры
        CalculatorController controller = loader.getController();

        // создаём сцену с начальным размером окна
        Scene scene = new Scene(root, 320, 420);

        // все нажатия клавиш на сцене передаём в контроллер
        scene.setOnKeyPressed(controller::onKeyPressed);

        stage.setTitle("Калькулятор");
        stage.setScene(scene);

        // размеры окна
        stage.setMinWidth(260);
        stage.setMinHeight(320);

        stage.show();
    }

    public static void main(String[] args) {
        // стандартный запуск javaFX-приложения
        launch(args);
    }
}