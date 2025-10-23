package com.example.pongmiquelllllllll;

import android.app.Activity;
import android.os.Bundle;

public class GameActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIParent gameView = new UIParent(this);
        setContentView(gameView);
    }
}
