package com.example.weatherapp3;

/**
 * Утилитный класс с бизнес-логикой приложения.
 * Вынесен отдельно для возможности unit-тестирования без Android-зависимостей.
 */
public class WeatherUtils {


    public static String formatTemperature(int temp) {
        if (temp > 0) {
            return "+" + temp;
        } else {
            return String.valueOf(temp);
        }
    }

    public static String getWindDirection(int deg) {
        if (deg < 0 || deg > 360) {
            return "неизвестно";
        }
        if (deg == 0 || deg == 360) return "северный";
        if (deg == 90)              return "восточный";
        if (deg == 180)             return "южный";
        if (deg == 270)             return "западный";
        if (deg > 0   && deg < 90)  return "северо-восточный";
        if (deg > 90  && deg < 180) return "южно-восточный";
        if (deg > 180 && deg < 270) return "южно-западный";
        return "северо-западный";
    }


    public static int parseTemperature(String json) {
        if (json == null) return Integer.MIN_VALUE;
        try {
            org.json.JSONObject obj = new org.json.JSONObject(json);
            double temp = obj.getJSONObject("main").getDouble("temp");
            return (int) Math.round(temp);
        } catch (org.json.JSONException e) {
            return Integer.MIN_VALUE;
        }
    }


    public static String parseDescription(String json) {
        try {
            org.json.JSONObject obj = new org.json.JSONObject(json);
            return obj.getJSONArray("weather")
                    .getJSONObject(0)
                    .getString("description");
        } catch (org.json.JSONException e) {
            return null;
        }
    }


    public static int parseWindSpeed(String json) {
        try {
            org.json.JSONObject obj = new org.json.JSONObject(json);
            return (int) obj.getJSONObject("wind").getDouble("speed");
        } catch (org.json.JSONException e) {
            return -1;
        }
    }
}
