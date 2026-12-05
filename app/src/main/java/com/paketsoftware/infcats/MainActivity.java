package com.paketsoftware.infcats;


import android.app.Activity;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.WindowMetrics;
import android.widget.FrameLayout;

import com.paketsoftware.infcats.reel.Reel;


public class MainActivity extends Activity {
    public static float X_DIV_Y = 1f;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowMetrics wm = getWindowManager().getCurrentWindowMetrics();
        Rect wSize = wm.getBounds();
        X_DIV_Y = (float)wSize.width()/(float)wSize.height();

        Rect wReel = new Rect(wSize);

        FrameLayout main = new FrameLayout(this);
        main.setLayoutParams(new FrameLayout.LayoutParams(wSize.width(), wSize.height()));
        Reel reel = new Reel(this);
        reel.setPool(new CatPool(this));
        reel.setSize(wReel);

        main.addView(reel);
        setContentView(main);
    }
}