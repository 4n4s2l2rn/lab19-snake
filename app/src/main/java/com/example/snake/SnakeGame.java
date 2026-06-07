package com.example.snake;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnakeGame {

    public enum Direction { UP, DOWN, LEFT, RIGHT }

    public static class Point {
        int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }
        boolean equals(Point o) { return x == o.x && y == o.y; }
    }

    private static final int COLS = 20;
    private static final int ROWS = 30;

    private List<Point> snake = new ArrayList<>();
    private Point food;
    private Direction direction = Direction.RIGHT;
    private boolean gameOver = false;
    private int score = 0;
    private Random random = new Random();

    public SnakeGame() { reset(); }

    public void reset() {
        snake.clear();
        snake.add(new Point(5, 10));
        snake.add(new Point(4, 10));
        snake.add(new Point(3, 10));
        direction = Direction.RIGHT;
        gameOver = false;
        score = 0;
        spawnFood();
    }

    private void spawnFood() {
        food = new Point(random.nextInt(COLS), random.nextInt(ROWS));
    }

    public void setDirection(Direction d) {
        // Empêcher demi-tour
        if (d == Direction.UP    && direction == Direction.DOWN)  return;
        if (d == Direction.DOWN  && direction == Direction.UP)    return;
        if (d == Direction.LEFT  && direction == Direction.RIGHT) return;
        if (d == Direction.RIGHT && direction == Direction.LEFT)  return;
        direction = d;
    }

    public void update() {
        if (gameOver) return;

        Point head = snake.get(0);
        Point newHead;

        switch (direction) {
            case UP:    newHead = new Point(head.x, head.y - 1); break;
            case DOWN:  newHead = new Point(head.x, head.y + 1); break;
            case LEFT:  newHead = new Point(head.x - 1, head.y); break;
            default:    newHead = new Point(head.x + 1, head.y); break;
        }

        // Collision mur
        if (newHead.x < 0 || newHead.x >= COLS || newHead.y < 0 || newHead.y >= ROWS) {
            gameOver = true; return;
        }

        // Collision corps
        for (Point p : snake) {
            if (newHead.equals(p)) { gameOver = true; return; }
        }

        snake.add(0, newHead);

        if (newHead.equals(food)) {
            score += 10;
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    public List<Point> getSnake()   { return snake; }
    public Point       getFood()    { return food; }
    public boolean     isGameOver() { return gameOver; }
    public int         getScore()   { return score; }
    public int         getCols()    { return COLS; }
    public int         getRows()    { return ROWS; }
}
