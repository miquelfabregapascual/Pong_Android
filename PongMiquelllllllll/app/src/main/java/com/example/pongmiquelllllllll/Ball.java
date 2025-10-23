package com.example.pongmiquelllllllll;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Ball extends DrawObject {

    private final Paddle paddleOne;
    private final Paddle paddleTwo;
    private final Paint paint;
    private final OnPointListener onPointListener;

    private Vector position;
    private Vector velocity;

    private boolean gameover;
    private boolean reset;

    private static final float SPEED_INCREMENT = 0.5f;  // Speed increment value

    public Ball(Context context, Paddle paddleOne, Paddle paddleTwo, OnPointListener onPointListener) {
        super(context);
        this.paddleOne = paddleOne;
        this.paddleTwo = paddleTwo;
        paint = new Paint();
        paint.setColor(Color.YELLOW);
        this.onPointListener = onPointListener;
        reset = true;
    }

    @Override
    public void draw(Canvas canvas) {
        if (reset) {
            position = new Vector(getDisplayWidth() / 2, getDisplayHeight() / 2);
            velocity = new Vector(-(getDisplayWidth() / 192), 0);
            reset = false;
        }

        float radius = 5 * getDensity();

        if (!gameover) {
            position.x += velocity.x;
            position.y += velocity.y;

            // Handle collision with paddle one
            if (velocity.x < 0 && position.x - radius < paddleOne.getWidth() && touchedPaddle(paddleOne)) {
                velocity.x *= -1;
                velocity.y += getVelocityY(paddleOne, radius);
                position.x = paddleOne.getWidth() + radius;

                // Increase speed
                incrementSpeed();
            }

            // Handle collision with paddle two
            if (velocity.x > 0 && position.x + radius > getDisplayWidth() - paddleTwo.getWidth() && touchedPaddle(paddleTwo)) {
                velocity.x *= -1;
                velocity.y += getVelocityY(paddleTwo, radius);
                position.x = getDisplayWidth() - paddleTwo.getWidth() - radius;

                // Increase speed
                incrementSpeed();
            }

            // Handle collision with walls
            if (touchedWall(getDisplayHeight(), radius)) {
                velocity.y *= -1;
            }
        }

        canvas.drawCircle(position.x, position.y, radius, paint);

        if (gameover && (position.x + radius < 0 || position.x - radius > getDisplayWidth())) {
            reset = true;
            if (velocity.x < 0) onPointListener.playerTwo();
            else onPointListener.playerOne();
        }

        if (position.x - radius < paddleOne.getWidth() - paddleOne.getThickness() || position.x + radius > getDisplayWidth() - paddleTwo.getWidth() + paddleTwo.getThickness()) {
            gameover = true;
        }
    }

    public void reset() {
        position = new Vector(getDisplayWidth() / 2, getDisplayHeight() / 2);
        velocity = new Vector(-(getDisplayWidth() / 192), 0);
        gameover = false;
        reset = true;
    }

    private boolean touchedWall(double wallHeight, float radius) {
        return position.y - radius <= 0 || position.y + radius >= wallHeight;
    }

    private boolean touchedPaddle(Paddle paddle) {
        return position.y > paddle.getHeight() && position.y < paddle.getHeight() + paddle.getLength();
    }

    private double getVelocityY(Paddle paddle, float radius) {
        Float[][] hitboxes = new Float[5][2];
        for (int i = 0; i < hitboxes.length; i++) {
            hitboxes[i][0] = (paddle.getLength() / hitboxes.length) * i + paddle.getHeight();
            hitboxes[i][1] = (paddle.getLength() / hitboxes.length) * (i + 1) + paddle.getHeight();
            if (i == 0) hitboxes[i][0] -= radius;
            else if (i == hitboxes.length - 1) hitboxes[i][1] += radius;
        }

        for (int i = 0; i < hitboxes.length; i++) {
            if (position.y > hitboxes[i][0] && position.y < hitboxes[i][1]) {
                switch (i) {
                    case 0:
                        return -4;
                    case 4:
                        return 4;
                    case 1:
                        return -2;
                    case 3:
                        return 2;
                }
            }
        }
        return 0;
    }

    private void incrementSpeed() {
        float speed = (float) Math.sqrt(velocity.x * velocity.x + velocity.y * velocity.y);
        float newSpeed = speed + SPEED_INCREMENT;
        float scale = newSpeed / speed;
        velocity.x *= scale;
        velocity.y *= scale;
    }

    public boolean isGameOver() {
        return gameover;
    }

    public interface OnPointListener {
        void playerOne();
        void playerTwo();
    }
}
