/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.module.watermark.data;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.watermark.data.TrustedHttp;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public final class WeatherService {
    private static final long REFRESH_MS = 900000L;
    private static final long RETRY_MS = 60000L;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "Furiah's Visuals weather");
            t.setDaemon(true);
            return t;
        }
    });
    private volatile Reading reading;
    private volatile String status = "No city set";
    private volatile boolean busy;
    private double lat = Double.NaN;
    private double lon = Double.NaN;
    private long nextFetchMs;
    private final List<Runnable> results = Collections.synchronizedList(new ArrayList());
    private boolean loggedFailure;

    public Reading reading() {
        return this.reading;
    }

    public String status() {
        return this.status;
    }

    public void tick(double latitude, double longitude) {
        if (Double.isNaN(latitude) || Double.isNaN(longitude)) {
            this.reading = null;
            this.status = "Choose your city in WaterMark > Weather";
            return;
        }
        long now = System.currentTimeMillis();
        if (latitude != this.lat || longitude != this.lon) {
            this.lat = latitude;
            this.lon = longitude;
            this.reading = null;
            this.nextFetchMs = 0L;
        }
        if (!this.busy && now >= this.nextFetchMs) {
            this.busy = true;
            this.nextFetchMs = now + 900000L;
            final double la = latitude;
            final double lo = longitude;
            this.worker.execute(new Runnable(){

                @Override
                public void run() {
                    WeatherService.this.fetch(la, lo);
                }
            });
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void fetch(double la, double lo) {
        try {
            String url = String.format(Locale.ROOT, "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code,is_day&timezone=auto", la, lo);
            JsonObject root = new JsonParser().parse(TrustedHttp.get(url)).getAsJsonObject();
            JsonObject cur = root.getAsJsonObject("current");
            float t = cur.get("temperature_2m").getAsFloat();
            int code = cur.get("weather_code").getAsInt();
            boolean day = cur.get("is_day").getAsInt() != 0;
            this.reading = new Reading(t, code, day, System.currentTimeMillis());
            this.status = "Updated at " + new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date());
            this.loggedFailure = false;
        }
        catch (Exception e) {
            this.nextFetchMs = System.currentTimeMillis() + 60000L;
            String string = this.status = this.reading == null ? "No weather yet (no connection?)" : "Could not update (keeping the last reading)";
            if (!this.loggedFailure) {
                this.loggedFailure = true;
                FuriahsVisuals.LOG.warn("WaterMark: weather request failed: {}", new Object[]{e.toString()});
            }
        }
        finally {
            this.busy = false;
        }
    }

    public void search(final String query, final String language, final SearchCallback callback) {
        this.worker.execute(new Runnable(){

            @Override
            public void run() {
                ArrayList<Place> places = new ArrayList<Place>();
                String error = null;
                try {
                    String url = "https://geocoding-api.open-meteo.com/v1/search?count=6&format=json&language=" + URLEncoder.encode(language, "UTF-8") + "&name=" + URLEncoder.encode(query.trim(), "UTF-8");
                    JsonObject root = new JsonParser().parse(TrustedHttp.get(url)).getAsJsonObject();
                    if (root.has("results") && root.get("results").isJsonArray()) {
                        JsonArray array = root.getAsJsonArray("results");
                        for (JsonElement e : array) {
                            JsonObject o = e.getAsJsonObject();
                            places.add(new Place(WeatherService.str(o, "name"), WeatherService.str(o, "admin1"), WeatherService.str(o, "country"), o.get("latitude").getAsDouble(), o.get("longitude").getAsDouble()));
                        }
                    }
                }
                catch (Exception e) {
                    error = "Search failed (no connection?)";
                }
                final ArrayList<Place> found = places;
                final String err = error;
                WeatherService.this.results.add(new Runnable(){

                    @Override
                    public void run() {
                        callback.done(found, err);
                    }
                });
            }
        });
    }

    public void locateByIp(final SearchCallback callback) {
        this.worker.execute(new Runnable(){

            @Override
            public void run() {
                ArrayList<Place> places = new ArrayList<Place>();
                String error = null;
                try {
                    JsonObject o = new JsonParser().parse(TrustedHttp.get("https://get.geojs.io/v1/ip/geo.json")).getAsJsonObject();
                    places.add(new Place(WeatherService.str(o, "city"), WeatherService.str(o, "region"), WeatherService.str(o, "country"), Double.parseDouble(o.get("latitude").getAsString()), Double.parseDouble(o.get("longitude").getAsString())));
                }
                catch (Exception e) {
                    error = "Could not find your location";
                }
                final ArrayList<Place> found = places;
                final String err = error;
                WeatherService.this.results.add(new Runnable(){

                    @Override
                    public void run() {
                        callback.done(found, err);
                    }
                });
            }
        });
    }

    public void pollCallbacks() {
        while (!this.results.isEmpty()) {
            Runnable r = this.results.remove(0);
            try {
                r.run();
            }
            catch (RuntimeException e) {
                FuriahsVisuals.LOG.warn("WaterMark: weather callback failed", (Throwable)e);
            }
        }
    }

    public void shutdown() {
        this.worker.shutdownNow();
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : "";
    }

    public static Kind kindOf(int code, boolean day) {
        if (code <= 1) {
            return day ? Kind.SUN : Kind.MOON;
        }
        if (code <= 3 || code == 45 || code == 48) {
            return Kind.CLOUDS;
        }
        if (code >= 51 && code <= 67 || code >= 80 && code <= 82) {
            return Kind.RAIN;
        }
        if (code >= 71 && code <= 77 || code == 85 || code == 86) {
            return Kind.SNOW;
        }
        if (code >= 95) {
            return Kind.STORM;
        }
        return Kind.CLOUDS;
    }

    public static interface SearchCallback {
        public void done(List<Place> var1, String var2);
    }

    public static final class Place {
        public final String name;
        public final String region;
        public final String country;
        public final double latitude;
        public final double longitude;

        public Place(String name, String region, String country, double latitude, double longitude) {
            this.name = name;
            this.region = region;
            this.country = country;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public String label() {
            StringBuilder sb = new StringBuilder(this.name);
            if (this.region != null && !this.region.isEmpty() && !this.region.equals(this.name)) {
                sb.append(", ").append(this.region);
            }
            if (this.country != null && !this.country.isEmpty()) {
                sb.append(", ").append(this.country);
            }
            return sb.toString();
        }
    }

    public static final class Reading {
        public final float temperatureC;
        public final int code;
        public final boolean day;
        public final long fetchedMs;

        Reading(float temperatureC, int code, boolean day, long fetchedMs) {
            this.temperatureC = temperatureC;
            this.code = code;
            this.day = day;
            this.fetchedMs = fetchedMs;
        }

        public Kind kind() {
            return WeatherService.kindOf(this.code, this.day);
        }
    }

    public static enum Kind {
        SUN,
        MOON,
        CLOUDS,
        RAIN,
        SNOW,
        STORM;

    }
}

