package com.paketsoftware.infcats.reel;

import android.content.Context;
import android.graphics.Rect;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;

public class Reel extends FrameLayout {
    Rect wSize;
    final ArrayList<ReelItem> items = new ArrayList<>();
    int itemIdx = 0;
    public int REEL_SIZE = 5;
    public float FLICK_PIXELS = 700f;
    public View touchPad;
    public ReelItemPool pool;

    public boolean scrolling = false;
    public boolean pressed = false;
    public float downTouchY = 0f;
    public float lastTouchY = 0f;
    public float downY = 0f;
    public long downNano = 0;
    long lastFrameNano = 0;
    float yTouchV = 0f;
    public int requested = 0;

    public Reel(Context context) {
        super(context);
        touchPad = new View(context);
        touchPad.setZ(1);
        setOnTouchListener(this::onTouch);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setFocusedByDefault(true);
        setDefaultFocusHighlightEnabled(false);
        requestFocus();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event.getRepeatCount() == 0) switch (keyCode) {
            case (KeyEvent.KEYCODE_DPAD_UP):
                scroll(itemIdx-1);
                postInvalidateOnAnimation();
                return true;
            case (KeyEvent.KEYCODE_DPAD_DOWN):
                scroll(itemIdx+1);
                postInvalidateOnAnimation();
                return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private boolean onTouch(View view, MotionEvent me) {
        switch (me.getAction()) {
            case (MotionEvent.ACTION_DOWN):
                if (!pressed && me.getRawY() > 40f) {
                    pressed = true;
                    downTouchY = me.getRawY();
                    lastTouchY = downTouchY;
                    downY = getTranslationY();
                    downNano = System.nanoTime();
                }
                return true;
            case (MotionEvent.ACTION_UP):
                if (pressed) {
                    pressed = false;
                    lastFrameNano = 0;
                    if (!scrolling && !items.isEmpty()) {
                        items.get(itemIdx).click(me.getRawX(), me.getRawY());
                    } else {
                        scrolling = false;

                        float pxSec = (me.getRawY() - downTouchY) / ((System.nanoTime()  - downNano)/ 1000000000f);
                        if (pxSec >= FLICK_PIXELS && yTouchV >  0f) {
                            scroll(itemIdx - 1);
                        } else if (pxSec <= -FLICK_PIXELS && yTouchV < 0f) {
                            scroll(itemIdx + 1);
                        } else scroll(-Math.round(getTranslationY() / wSize.height()));
                        postInvalidateOnAnimation();
                    }

                }
                return true;
            case (MotionEvent.ACTION_MOVE):
                if (!pressed) return true;
                float y = me.getRawY();
                if (scrolling || Math.abs(y - downTouchY) > 10f) {
                    scrolling = true;
                    setTranslationY(downY + (y - downTouchY));
                    yTouchV = y - lastTouchY;
                    lastTouchY = y;
                }
                return true;
            case (MotionEvent.ACTION_CANCEL):
                return true;
        }
        return false;
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        if (changedView == this) {
            if (!items.isEmpty()) {
                if (visibility == VISIBLE) items.get(itemIdx).play();
                else if (visibility == GONE) items.get(itemIdx).pause();
            }
        }
        super.onVisibilityChanged(changedView, visibility);
    }

    public void requestIfNeed() {
        if (itemIdx > REEL_SIZE) {
            int requestSize = Math.min((itemIdx - REEL_SIZE) - requested, items.size());
            if (requestSize <= 0) return;

            itemIdx -= requestSize;
            float shiftPx = requestSize * wSize.height();
            downY += shiftPx;
            setTranslationY(getTranslationY()+shiftPx);
            synchronized (items) {
                for (int i = 0; i < requestSize; i++) {
                    ReelItem item = items.remove(0);
                    item.release();
                    removeView(item);
                    pool.requestItem();
                    requested++;
                }
                for (int i = 0; i < items.size(); i++) {
                    items.get(i).setY(i * wSize.height());
                }
            }
        }
    }

    private void updateVisibility() {
        for (int i = 0; i < items.size(); i++) {
            ReelItem item = items.get(i);
            if (Math.abs(i - itemIdx) <= 1) {
                if (!item.prepared) item.prepare();
            } else {
                if (item.prepared) item.unprepare();
            }
        }
    }
    public int clamp(int v, int from, int to) {
        return Math.max(from, Math.min(v, to));
    }
    public void onLoaded(ReelItem item) {
        synchronized (items) {
            if (items.size() >= REEL_SIZE*2 || requested <= 0) return;
            if (Math.abs(itemIdx-items.size()) <= 1) {
                item.prepare();
            }
            requested -= 1;
            int idx = items.size();
            items.add(item);
            item.setSize(wSize);
            item.setY(idx * wSize.height());
            addView(item);
            if (itemIdx == items.size()-1) item.play();
        }
    }
    public void setPool(ReelItemPool pool) {
        this.pool = pool;
        this.pool.setOnLoaded(this::onLoaded);
        int need = Math.max(REEL_SIZE*2 - (items.size()+requested), 0);
        for (int i = 0; i < need; i++) {
            requested++;
            pool.requestItem();
        }
    }
    @Override
    public void computeScroll() {
        if (scrolling) return;
        if (lastFrameNano == 0) {
            lastFrameNano = System.nanoTime();
            postInvalidateOnAnimation();
            return;
        }
        int targetY = -itemIdx*wSize.height();
        float currY = getTranslationY();
        float delta = targetY-currY;

        float deltaSeconds = (System.nanoTime() - lastFrameNano)/1000000000f;
        lastFrameNano = System.nanoTime();

        if (Math.abs(delta) < 0.75f) {
            setTranslationY(targetY);
            lastFrameNano = 0;
            return;
        }
        float factor = deltaSeconds * 20f;
        if (factor > 1f) factor = 1f;
        setTranslationY(currY+delta*factor);
        postInvalidateOnAnimation();
    }
    public void scroll(int to) {
        to = clamp(to, 0, items.size()-1 );
        if (itemIdx == to) return;
        items.get(itemIdx).stop();
        pool.onScrolled(items.get(itemIdx));
        itemIdx = to;
        items.get(itemIdx).play();
        requestIfNeed();
        updateVisibility();
        postInvalidateOnAnimation();
    }
    public void setSize(Rect rect) {
        wSize = rect;
        setLayoutParams(new LayoutParams(rect.width(), rect.height() * REEL_SIZE * 2));
        touchPad.setLayoutParams(getLayoutParams());
        for (ReelItem item: items) {
            item.setSize(rect);
        }
    }
}
