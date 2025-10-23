package com.example.pongmiquelllllllll;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class UIParent extends View {

    public enum PLAYER {
        ONE, TWO
    }

    private final Point pointOne;
    private final Point pointTwo;
    private final Ball ball;
    private final Paddle paddleOne;
    private final Paddle paddleTwo;
    private String winnerMessage = "";
    private boolean gameEnded;
    private final Handler handler = new Handler();
    private final Runnable gameLoop;
    private float mainMenuButtonLeft, mainMenuButtonTop, mainMenuButtonRight, mainMenuButtonBottom;

    public UIParent(Context context) {
        this(context, null);
    }

    public UIParent(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public UIParent(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);

        setBackgroundColor(getResources().getColor(android.R.color.black));

        pointOne = new Point(context, PLAYER.ONE);
        pointTwo = new Point(context, PLAYER.TWO);
        paddleOne = new Paddle(context, PLAYER.ONE);
        paddleTwo = new Paddle(context, PLAYER.TWO);
        ball = new Ball(context, paddleOne, paddleTwo, new Ball.OnPointListener() {
            @Override
            public void playerOne() {
                pointOne.point++;
                checkWinner();
                if (!gameEnded) {
                    reset();
                }
            }

            @Override
            public void playerTwo() {
                pointTwo.point++;
                checkWinner();
                if (!gameEnded) {
                    reset();
                }
            }

            private void reset() {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Thread.sleep(1000);
                            ball.reset();
                            paddleOne.reset();
                            paddleTwo.reset();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }).start();
            }
        });

        gameLoop = new Runnable() {
            @Override
            public void run() {
                invalidate();
                handler.postDelayed(this, 16); // Approx 60 fps
            }
        };
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        handler.post(gameLoop);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(gameLoop);
    }

    private void checkWinner() {
        if (pointOne.point >= 7) {
            winnerMessage = "Red Wins!";
            gameEnded = true;
        } else if (pointTwo.point >= 7) {
            winnerMessage = "Blue Wins!";
            gameEnded = true;
        }
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);

        if (gameEnded) {
            Paint paint = new Paint();
            paint.setColor(Color.WHITE);
            paint.setTextSize(40 * getDensity());
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(winnerMessage, getDisplayWidth() / 2, getDisplayHeight() / 2, paint);

            paint.setTextSize(30 * getDensity());
            canvas.drawText("Tap to Restart", getDisplayWidth() / 2, getDisplayHeight() / 2 + 50 * getDensity(), paint);

            // Draw the Main Menu button
            mainMenuButtonLeft = getDisplayWidth() / 2 - 150 * getDensity();
            mainMenuButtonTop = getDisplayHeight() / 2 + 100 * getDensity();
            mainMenuButtonRight = getDisplayWidth() / 2 + 150 * getDensity();
            mainMenuButtonBottom = getDisplayHeight() / 2 + 150 * getDensity();

            paint.setColor(Color.LTGRAY);
            canvas.drawRect(mainMenuButtonLeft, mainMenuButtonTop, mainMenuButtonRight, mainMenuButtonBottom, paint);

            paint.setColor(Color.BLACK);
            paint.setTextSize(30 * getDensity());
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Main Menu", getDisplayWidth() / 2, mainMenuButtonTop + 35 * getDensity(), paint);
        } else {
            pointOne.draw(canvas);
            pointTwo.draw(canvas);
            paddleOne.draw(canvas);
            paddleTwo.draw(canvas);
            ball.draw(canvas);

            if (ball.isGameOver()) {
                gameEnded = true;
                checkWinner();
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameEnded) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                float x = event.getX();
                float y = event.getY();

                // Check if the Main Menu button was clicked
                if (x > mainMenuButtonLeft && x < mainMenuButtonRight && y > mainMenuButtonTop && y < mainMenuButtonBottom) {
                    goToMainMenu();
                } else {
                    resetGame();
                }
            }
            return true; // Ignore other touch events if the game has ended
        }

        try {
            int num = event.getPointerCount();
            for (int a = 0; a < num; a++) {
                int x = (int) event.getX(event.getPointerId(a));
                int y = (int) event.getY(event.getPointerId(a));
                if (x < getMeasuredWidth() / 2) paddleOne.move(y);
                else paddleTwo.move(y);
            }
        } catch (Exception ignored) {
        }
        return true;
    }

    private void resetGame() {
        pointOne.point = 0;
        pointTwo.point = 0;
        gameEnded = false;
        winnerMessage = "";
        ball.reset();
        paddleOne.reset();
        paddleTwo.reset();
        handler.post(gameLoop); // Restart the game loop
        invalidate(); // Redraw the view
    }

    private void goToMainMenu() {
        Context context = getContext();
        Intent intent = new Intent(context, MainMenuActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        int desiredWidth = getResources().getDisplayMetrics().widthPixels;
        int desiredHeight = getResources().getDisplayMetrics().heightPixels;

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        int width;
        int height;

        if (widthMode == MeasureSpec.EXACTLY) width = widthSize;
        else if (widthMode == MeasureSpec.AT_MOST) width = Math.min(desiredWidth, widthSize);
        else width = desiredWidth;

        if (heightMode == MeasureSpec.EXACTLY) height = heightSize;
        else if (heightMode == MeasureSpec.AT_MOST) height = Math.min(desiredHeight, heightSize);
        else height = desiredHeight;

        setMeasuredDimension(width, height);
    }

    protected float getDisplayWidth() {
        return getResources().getDisplayMetrics().widthPixels;
    }

    protected float getDisplayHeight() {
        return getResources().getDisplayMetrics().heightPixels;
    }

    protected float getDensity() {
        return getResources().getDisplayMetrics().density;
    }
}
