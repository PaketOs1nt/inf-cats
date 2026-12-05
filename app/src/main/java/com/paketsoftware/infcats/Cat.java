package com.paketsoftware.infcats;

import android.util.JsonReader;

import java.io.IOException;

public class Cat {
    public String id = null;
    public String url = null;
    public int width = 0;
    public int height = 0;

    public static Cat readJson(JsonReader j) throws IOException {
        j.beginObject();
        Cat c = new Cat();
        while (j.hasNext()) {
            String k = j.nextName();
            switch (k) {
                case "id":
                    c.id = j.nextString();
                    break;
                case "url":
                    c.url = j.nextString();
                    break;
                case "width":
                    c.width = j.nextInt();
                    break;
                case "height":
                    c.height = j.nextInt();
                    break;
                default: j.skipValue();
            }
        }
        j.endObject();
        return c;
    }
}
