package com.example.snake;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class SnakeView extends SurfaceView implements Runnable {

    private Thread gameThread;
    private SurfaceHolder holder;
    private volatile boolean playing = false;

    private SnakeGame game = new SnakeGame();
    private Paint paint = new Paint();

    private float touchStartX, touchStartY;
    private static final long UPDATE_INTERVAL_MS = 150;

    public SnakeView(Context context) {
        super(context);
        holder = getHolder();
        setOnTouchListener((v, e) -> { handleTouch(e); return true; });
    }

    @Override
    public void run() {
        while (playing) {
            long start = System.currentTimeMillis();
            game.update();
            draw();
            long elapsed = System.currentTimeMillis() - start;
            long sleep = UPDATE_INTERVAL_MS - elapsed;
            if (sleep > 0) {
                try { Thread.sleep(sleep); } catch (InterruptedException ignored) {}
            }
        }
    }

    private void draw() {
        if (!holder.getSurface().isValid()) return;
        Canvas canvas = holder.lockCanvas();
        if (canvas == null) return;

        int w = canvas.getWidth();
        int h = canvas.getHeight();
        int cols = game.getCols();
        int rows = game.getRows();
        float cellW = (float) w / cols;
        float cellH = (float) h / rows;

        // Fond
        canvas.drawColor(Color.parseColor("#0D1117"));

        // Grille (optionnelle, très discrète)
        paint.setColor(Color.parseColor("#161B22"));
        paint.setStrokeWidth(1f);
        for (int i = 0; i <= cols; i++) canvas.drawLine(i * cellW, 0, i * cellW, h, paint);
        for (int j = 0; j <= rows; j++) canvas.drawLine(0, j * cellH, w, j * cellH, paint);

        // Nourriture
        paint.setColor(Color.parseColor("#FF4444"));
        SnakeGame.Point food = game.getFood();
        RectF foodRect = new RectF(
                food.x * cellW + 2, food.y * cellH + 2,
                (food.x + 1) * cellW - 2, (food.y + 1) * cellH - 2);
        canvas.drawOval(foodRect, paint);

        // Serpent
        for (int i = 0; i < game.getSnake().size(); i++) {
            SnakeGame.Point p = game.getSnake().get(i);
            paint.setColor(i == 0
                    ? Color.parseColor("#3FB950")   // tête
                    : Color.parseColor("#238636")); // corps
            RectF rect = new RectF(
                    p.x * cellW + 1, p.y * cellH + 1,
                    (p.x + 1) * cellW - 1, (p.y + 1) * cellH - 1);
            canvas.drawRoundRect(rect, 4f, 4f, paint);
        }

        // Score
        paint.setColor(Color.WHITE);
        paint.setTextSize(48f);
        canvas.drawText("Score : " + game.getScore(), 20, 60, paint);

        // Game Over
        if (game.isGameOver()) {
            paint.setColor(Color.parseColor("#FF4444"));
            paint.setTextSize(80f);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("GAME OVER", w / 2f, h / 2f - 40, paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(40f);
            canvas.drawText("Toucher pour rejouer", w / 2f, h / 2f + 20, paint);
            paint.setTextAlign(Paint.Align.LEFT);
        }

        holder.unlockCanvasAndPost(canvas);
    }

    private void handleTouch(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            touchStartX = e.getX();
            touchStartY = e.getY();
        } else if (e.getAction() == MotionEvent.ACTION_UP) {
            if (game.isGameOver()) { game.reset(); return; }
            float dx = e.getX() - touchStartX;
            float dy = e.getY() - touchStartY;
            if (Math.abs(dx) > Math.abs(dy)) {
                game.setDirection(dx > 0
                        ? SnakeGame.Direction.RIGHT
                        : SnakeGame.Direction.LEFT);
            } else {
                game.setDirection(dy > 0
                        ? SnakeGame.Direction.DOWN
                        : SnakeGame.Direction.UP);
            }
        }
    }

    public void pause()  { playing = false; try { gameThread.join(); } catch (InterruptedException ignored) {} }
    public void resume() { playing = true; gameThread = new Thread(this); gameThread.start(); }
}
