package com.paketsoftware.infcats;

import android.content.Context;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import com.paketsoftware.infcats.reel.ReelItem;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CatItem extends ReelItem {
    public static final ExecutorService IMAGE_WORKER = Executors.newFixedThreadPool(5);
    ImageView imgV;
    HttpURLConnection conn = null;
    public CatItem(Context context) {
        super(context);
        imgV = new ImageView(context);
        addView(imgV);
    }

    public void setImageURL(String url) {
        IMAGE_WORKER.execute(() -> {
            try {
                conn = (HttpURLConnection)new URL(url).openConnection();
                conn.setConnectTimeout(1000);
                conn.setReadTimeout(3000);
                try(InputStream is = conn.getInputStream())  {
                    Drawable bmp = Drawable.createFromStream(is, null);
                    if (bmp instanceof AnimatedImageDrawable) ((AnimatedImageDrawable)bmp).start();
                    post(()->imgV.setImageDrawable(bmp));
                } catch (IOException ignored) {} finally {
                    conn.disconnect();
                }
            } catch (IOException ignored) {}
        });
    }
    @Override
    public void release() {
        if (conn != null) {
            IMAGE_WORKER.execute(conn::disconnect);
        }
        if (imgV.getDrawable() instanceof AnimatedImageDrawable) ((AnimatedImageDrawable) imgV.getDrawable()).stop();
        imgV.setImageDrawable(null);
        conn = null;
    }
}
