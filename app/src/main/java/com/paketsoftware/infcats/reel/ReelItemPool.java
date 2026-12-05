package com.paketsoftware.infcats.reel;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

public abstract class ReelItemPool {
    public Context context;
    public Handler mainHandler;
    public ReelItemPool(Context context) {
        this.context = context;
        mainHandler = new Handler(Looper.getMainLooper());
    }
    public void setOnLoaded(ReelItemLoaded onLoaded) {
        this.onLoaded = onLoaded;
    }

    public ReelItemLoaded onLoaded;
    public abstract void requestItem();
    public abstract void onScrolled(ReelItem item);
}
