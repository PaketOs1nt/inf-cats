package com.paketsoftware.infcats;

import android.content.Context;
import android.util.JsonReader;

import com.paketsoftware.infcats.reel.ReelItem;
import com.paketsoftware.infcats.reel.ReelItemPool;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CatPool extends ReelItemPool {
    public static final int POOL_MIN_SIZE = 20;
    public static final int POOL_MAX_SIZE = 30;
    public static final int POOL_BATCH_SIZE = 10;
    public static final String API_URL = "https://api.thecatapi.com/v1/images/search?limit=";
    public static final ExecutorService POOL_WORKER = Executors.newFixedThreadPool(5);
    public final ArrayList<Cat> pool = new ArrayList<>();
    public void sortVertical() {
        synchronized (pool) {
            pool.sort(
                (a, b) -> Float.compare(
                    Math.abs((float) b.width / (float) b.height - MainActivity.X_DIV_Y),
                    Math.abs((float) a.width / (float) a.height - MainActivity.X_DIV_Y)
                )
            );
        }
    }
    public void checkPool() {
        synchronized (pool) {
            if (pool.size() < POOL_MIN_SIZE) {
                int need = POOL_MAX_SIZE - pool.size();
                while (pool.size() < POOL_MIN_SIZE) {
                    try (InputStream is = new URL(API_URL + Math.min(need, POOL_BATCH_SIZE)).openStream()){
                        JsonReader j = new JsonReader(new InputStreamReader(is));
                        j.beginArray();
                        while (j.hasNext()) {
                            Cat c = Cat.readJson(j);
                            pool.add(c);
                            need -= 1;
                        }
                        j.endArray();
                    } catch (IOException e) {
                        e.printStackTrace();
                        try {
                            wait(1000);
                        } catch (InterruptedException ignored) {}
                    }
                }
            }
        }
    }
    public CatPool(Context context) {
        super(context);
    }

    @Override
    public void requestItem() {
        POOL_WORKER.execute(()->{
            checkPool();
            sortVertical();
            Cat c;
            synchronized (pool) {
                c = pool.remove(pool.size()-1);
            }
            mainHandler.post(()-> {
                CatItem ci = new CatItem(context);
                ci.setImageURL(c.url);
                onLoaded.loaded(ci);
            });
        });
    }

    @Override
    public void onScrolled(ReelItem item) {

    }
}
