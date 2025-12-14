package com.example.weatherapp3;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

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

        result_info = findViewById(R.id.result_info);
        result_info2 = findViewById(R.id.result_info2);
        result_info3 = findViewById(R.id.result_info3);
        logo_info = findViewById(R.id.logo);

        SharedPreferences prefs = getSharedPreferences("weather", MODE_PRIVATE);
        String city = prefs.getString("selected_city", null);

        String key = "58e1d7a487b495425a51618f04e040da";
        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + city + "&appid=" + key + "&units=metric&lang=ru";


        logo_info.setText("В ГОРОДЕ " + "\n" + city);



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
        }

        @Override
        protected String doInBackground(String... strings) {

            HttpURLConnection connection = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(strings[0]);
                connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                InputStream stream = connection.getInputStream();
                reader = new BufferedReader(new InputStreamReader(stream));

                StringBuilder buffer = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    buffer.append(line).append("\n");
                }

                return buffer.toString();

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (connection != null) connection.disconnect();
                try {
                    if (reader != null) reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            return null;
        }

        @SuppressLint("SetTextI18n")
        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            try {
                JSONObject jsonObject = new JSONObject(result);


                double temp = jsonObject.getJSONObject("main").getDouble("temp");
                int tempRounded = (int) Math.round(temp);


                String tempText;
                if (tempRounded > 0) {
                    tempText = "+" + tempRounded;
                } else {
                    tempText = String.valueOf(tempRounded);
                }


                int deg = jsonObject.getJSONObject("wind").getInt("deg");
                String finallyDeg;
                int speed = (int) jsonObject.getJSONObject("wind").getDouble("speed");

                if (deg == 0 || deg == 360){
                    finallyDeg = "северный";
                } else if (deg == 90){
                    finallyDeg = "восточный";
                } else if (deg == 180){
                    finallyDeg = "южный";
                } else if (deg == 270){
                    finallyDeg = "западный";
                } else if (deg > 0 && deg < 90) {
                    finallyDeg = "северо-восточный";
                } else if (deg > 90 && deg < 180) {
                    finallyDeg = "южно-восточный";
                } else if (deg > 180 && deg < 270) {
                    finallyDeg = "южно-западный";
                } else {
                    finallyDeg = "северо-западный";
                }


                JSONArray weatherArray = jsonObject.getJSONArray("weather");
                JSONObject weatherObject = weatherArray.getJSONObject(0);
                String description = weatherObject.getString("description");


                result_info.setText(
                                 tempText + "°C"
                );

                result_info2.setText(
                                description
                );

                result_info3.setText(
                                "ветер " + finallyDeg + "\n" +
                                speed + " м/с"
                );

            } catch (JSONException e) {
                e.printStackTrace();
                result_info.setText("Ошибка обработки JSON");
            }



        }
    }
}
