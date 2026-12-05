package com.paketsoftware.infcats.reel;

import android.content.Context;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

public class ReelItem extends FrameLayout {
    Rect wSize;
    public LayoutParams lp;
    public boolean prepared = false;
    public ReelItem(Context context) {
        super(context);
        lp = new LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
        );
        lp.gravity = Gravity.CENTER;
        setVisibility(GONE);
    }

    public void setSize(Rect rect) {
        wSize = rect;
        setLayoutParams(new LayoutParams(rect.width(), rect.height()));
    }

    public void pause() { }
    public void click(float x, float y) {

    }
    public void addInputView(View child) {
        child.setZ(2);
        super.addView(child);
    }
    public void release() {

    }
    public void prepare() {
        setVisibility(VISIBLE);
        prepared = true;
    }
    public void unprepare() {
        prepared = false;
        setVisibility(GONE);
    }
    public void play() {

    }
    public void stop() {

    }
}
