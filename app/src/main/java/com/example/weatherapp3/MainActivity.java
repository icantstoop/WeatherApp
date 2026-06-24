package com.example.weatherapp3;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "WeatherApp";
    private static final String API_KEY = "58e1d7a487b495425a51618f04e040da";

    private TextView result_info;
    private TextView logo_info;
    private TextView result_info2;
    private TextView result_info3;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        result_info  = findViewById(R.id.result_info);
        result_info2 = findViewById(R.id.result_info2);
        result_info3 = findViewById(R.id.result_info3);
        logo_info    = findViewById(R.id.logo);

        SharedPreferences prefs = getSharedPreferences("weather", MODE_PRIVATE);
        String city = prefs.getString("selected_city", null);


        if (city == null) {
            Log.w(TAG, "Город не выбран — запрос к API не выполняется");
            logo_info.setText("WeatherApp");
            result_info.setText("Выберите город");
            return;
        }

        logo_info.setText("В ГОРОДЕ \n" + city);

        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + city + "&appid=" + API_KEY + "&units=metric&lang=ru";

        Log.i(TAG, "Запрос погоды для города: " + city);
        new GetURLData().execute(url);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void startCityActivity(View v) {
        Intent intent = new Intent(this, cityActivity.class);
        startActivity(intent);
    }

    public void startAthorActivity(View v) {
        Intent intent = new Intent(this, Athor.class);
        startActivity(intent);
    }

    @SuppressLint("StaticFieldLeak")
    private class GetURLData extends AsyncTask<String, String, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            result_info.setText("Ожидайте...");
            Log.d(TAG, "Начало запроса к API");
        }

        @Override
        protected String doInBackground(String... strings) {
            HttpURLConnection connection = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(strings[0]);
                Log.d(TAG, "URL запроса: " + strings[0]);

                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.connect();

                int responseCode = connection.getResponseCode();
                Log.i(TAG, "HTTP код ответа: " + responseCode);

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    Log.e(TAG, "Ошибка API: код " + responseCode);
                    return "HTTP_ERROR:" + responseCode;
                }

                InputStream stream = connection.getInputStream();
                reader = new BufferedReader(new InputStreamReader(stream));

                StringBuilder buffer = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    buffer.append(line).append("\n");
                }

                Log.d(TAG, "Ответ получен, длина: " + buffer.length() + " символов");
                return buffer.toString();

            } catch (IOException e) {
                Log.e(TAG, "Ошибка сети: " + e.getMessage());
                return "NETWORK_ERROR";
            } finally {
                if (connection != null) connection.disconnect();
                try {
                    if (reader != null) reader.close();
                } catch (IOException e) {
                    Log.e(TAG, "Ошибка закрытия потока: " + e.getMessage());
                }
            }
        }

        @SuppressLint("SetTextI18n")
        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result == null || result.equals("NETWORK_ERROR")) {
                Log.e(TAG, "Нет соединения с сервером");
                result_info.setText("Нет соединения");
                result_info2.setText("Проверьте интернет");
                result_info3.setText("");
                return;
            }
            if (result.startsWith("HTTP_ERROR:")) {
                String code = result.replace("HTTP_ERROR:", "");
                Log.e(TAG, "Сервер вернул ошибку: " + code);
                result_info.setText("Ошибка сервера");
                result_info2.setText("Код: " + code);
                result_info3.setText("");
                return;
            }


            try {
                JSONObject jsonObject = new JSONObject(result);

                double temp = jsonObject.getJSONObject("main").getDouble("temp");
                int tempRounded = (int) Math.round(temp);
                String tempText = WeatherUtils.formatTemperature(tempRounded);

                int deg   = jsonObject.getJSONObject("wind").getInt("deg");
                int speed = (int) jsonObject.getJSONObject("wind").getDouble("speed");
                String windDir = WeatherUtils.getWindDirection(deg);

                String description = jsonObject.getJSONArray("weather")
                        .getJSONObject(0).getString("description");

                Log.i(TAG, "Погода: " + tempRounded + "°C, " + description
                        + ", ветер " + windDir + " " + speed + " м/с");

                result_info.setText(tempText + "°C");
                result_info2.setText(description);
                result_info3.setText("ветер " + windDir + "\n" + speed + " м/с");

            } catch (JSONException e) {
                Log.e(TAG, "Ошибка парсинга JSON: " + e.getMessage());
                result_info.setText("Ошибка данных");
                result_info2.setText("Не удалось разобрать ответ");
                result_info3.setText("");
            }
        }
    }
}
