package task2;

import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// контроллер окна с фигурами: рисование, перетаскивание, смена цвета
public class ShapesController {

    @FXML
    private Canvas canvas;

    @FXML
    private Pane canvasPane;

    // список фигур в порядке отрисовки: последний элемент рисуется поверх остальных
    private final List<DrawableFigure> figures = new ArrayList<>();
    private final Random random = new Random();

    // состояние перетаскивания
    private DrawableFigure dragging = null;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    @FXML
    private void initialize() {
        // растягиваем холст на всю панель
        canvas.widthProperty().bind(canvasPane.widthProperty());
        canvas.heightProperty().bind(canvasPane.heightProperty());

        // при изменении размера холста перерисовываем фигуры
        canvas.widthProperty().addListener((obs, oldVal, newVal) -> redraw());
        canvas.heightProperty().addListener((obs, oldVal, newVal) -> redraw());

        // обработчики мыши
        canvas.setOnMousePressed(this::onMousePressed);
        canvas.setOnMouseDragged(this::onMouseDragged);
        canvas.setOnMouseReleased(this::onMouseReleased);
    }

    @FXML
    private void onAddCircle() {
        // случайный радиус от 20 до 60
        double radius = 20 + random.nextDouble() * 40;
        addRandomFigure(new Circle(radius));
    }

    @FXML
    private void onAddRectangle() {
        // случайные размеры
        double width = 30 + random.nextDouble() * 80;
        double height = 20 + random.nextDouble() * 60;
        addRandomFigure(new Rectangle(width, height));
    }

    @FXML
    private void onClear() {
        figures.clear();
        redraw();
    }

    // добавляет фигуру в случайное место, чтобы она помещалась в холст
    private void addRandomFigure(Figure figure) {
        double w;
        double h;
        if (figure instanceof Circle c) {
            w = c.getRadius() * 2;
            h = c.getRadius() * 2;
        } else {
            Rectangle r = (Rectangle) figure;
            w = r.getWidth();
            h = r.getHeight();
        }

        // координаты левого верхнего угла ограничивающего прямоугольника
        double maxX = Math.max(0, canvas.getWidth() - w);
        double maxY = Math.max(0, canvas.getHeight() - h);
        double x = random.nextDouble() * maxX;
        double y = random.nextDouble() * maxY;

        figures.add(new DrawableFigure(figure, x, y, randomColor()));
        redraw();
    }

    // случайный цвет
    private Color randomColor() {
        return Color.color(random.nextDouble(), random.nextDouble(), random.nextDouble());
    }

    // перерисовка всех фигур на холсте
    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // рисуем в порядке списка: последний элемент окажется сверху
        for (DrawableFigure df : figures) {
            gc.setFill(df.getColor());
            if (df.getFigure() instanceof Circle c) {
                gc.fillOval(df.getX(), df.getY(), c.getRadius() * 2, c.getRadius() * 2);
            } else if (df.getFigure() instanceof Rectangle r) {
                gc.fillRect(df.getX(), df.getY(), r.getWidth(), r.getHeight());
            }
        }
    }

    private void onMousePressed(MouseEvent e) {
        double x = e.getX();
        double y = e.getY();

        // ищем верхнюю фигуру под курсором
        DrawableFigure top = findTopAt(x, y);
        if (top == null) {
            return;
        }

        if (e.getButton() == MouseButton.PRIMARY) {
            // захват левой кнопкой: поднимаем фигуру на первый план
            figures.remove(top);
            figures.add(top);

            dragging = top;
            dragOffsetX = x - top.getX();
            dragOffsetY = y - top.getY();
            redraw();
        } else if (e.getButton() == MouseButton.SECONDARY) {
            // правая кнопка: меняем цвет на случайный
            top.setColor(randomColor());
            redraw();
        }
    }

    private void onMouseDragged(MouseEvent e) {
        if (dragging != null) {
            dragging.moveTo(e.getX() - dragOffsetX, e.getY() - dragOffsetY);
            redraw();
        }
    }

    private void onMouseReleased(MouseEvent e) {
        dragging = null;
    }

    // возвращает верхнюю фигуру, содержащую точку (x, y), или null
    private DrawableFigure findTopAt(double x, double y) {
        for (int i = figures.size() - 1; i >= 0; i--) {
            if (figures.get(i).contains(x, y)) {
                return figures.get(i);
            }
        }
        return null;
    }
}