package task2;

import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import javafx.scene.paint.Color;

// обертка над фигурой из geometry2d: хранит позицию и цвет для отрисовки
public class DrawableFigure {

    private final Figure figure;
    // координаты левого верхнего угла ограничивающего прямоугольника
    private double x;
    private double y;
    private Color color;

    public DrawableFigure(Figure figure, double x, double y, Color color) {
        this.figure = figure;
        this.x = x;
        this.y = y;
        this.color = color;
    }

    public Figure getFigure() {
        return figure;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void moveTo(double newX, double newY) {
        this.x = newX;
        this.y = newY;
    }

    // ширина ограничивающего прямоугольника фигуры
    public double getWidth() {
        if (figure instanceof Circle c) {
            return c.getRadius() * 2;
        }
        if (figure instanceof Rectangle r) {
            return r.getWidth();
        }
        throw new IllegalStateException("неизвестный тип фигуры: " + figure.getClass());
    }

    // высота ограничивающего прямоугольника фигуры
    public double getHeight() {
        if (figure instanceof Circle c) {
            return c.getRadius() * 2;
        }
        if (figure instanceof Rectangle r) {
            return r.getHeight();
        }
        throw new IllegalStateException("неизвестный тип фигуры: " + figure.getClass());
    }

    // проверка попадания точки (клика мыши) в фигуру
    public boolean contains(double px, double py) {
        if (figure instanceof Circle c) {
            // для круга проверяем расстояние от центра до точки
            double cx = x + c.getRadius();
            double cy = y + c.getRadius();
            double dx = px - cx;
            double dy = py - cy;
            return dx * dx + dy * dy <= c.getRadius() * c.getRadius();
        }
        // для прямоугольника проверяем границы
        return px >= x && px <= x + getWidth()
                && py >= y && py <= y + getHeight();
    }
}