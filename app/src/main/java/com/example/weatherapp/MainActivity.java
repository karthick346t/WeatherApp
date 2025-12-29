package com.example.weatherapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView cityNameText, temperatureText, humidityText, descriptionText, windText;
    private ImageView weatherIcon;
    private Button refreshButton;
    private EditText cityNameInput;

    private static final String API_KEY = "a036f1a581c1db7137716f162b122e58";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cityNameText = findViewById(R.id.cityNameText);
        temperatureText = findViewById(R.id.temperatureText);
        humidityText = findViewById(R.id.humidityText);
        windText = findViewById(R.id.windText);
        descriptionText = findViewById(R.id.descriptionText);
        weatherIcon = findViewById(R.id.weatherIcon);
        refreshButton = findViewById(R.id.fetchWeatherButton);
        cityNameInput = findViewById(R.id.cityNameInput);

        refreshButton.setOnClickListener(v -> {
            String cityName = cityNameInput.getText().toString().trim();
            if (!cityName.isEmpty()) {
                FetchWeatherData(cityName);
            } else {
                cityNameInput.setError("Please enter a city name");
            }
        });

        // Default City
        FetchWeatherData("Mumbai");
    }

    private void FetchWeatherData(String cityName) {

        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + cityName + "&appid=" + API_KEY + "&units=metric";

        ExecutorService executorService = Executors.newSingleThreadExecutor();

        executorService.execute(() -> {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).build();

            try {
                Response response = client.newCall(request).execute();

                if (!response.isSuccessful()) {
                    runOnUiThread(() -> cityNameText.setText("City Not Found"));
                    return;
                }

                String result = response.body() != null ? response.body().string() : null;
                runOnUiThread(() -> updateUI(result));

            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> cityNameText.setText("Network Error"));
            }
        });
    }

    private void updateUI(String result) {
        if (result != null) {
            try {
                JSONObject jsonObject = new JSONObject(result);
                JSONObject main = jsonObject.getJSONObject("main");

                double temperature = main.getDouble("temp");
                double humidity = main.getDouble("humidity");
                double windSpeed = jsonObject.getJSONObject("wind").getDouble("speed");

                String description = jsonObject
                        .getJSONArray("weather")
                        .getJSONObject(0)
                        .getString("description");

                String iconCode = jsonObject
                        .getJSONArray("weather")
                        .getJSONObject(0)
                        .getString("icon");

                // BUILD ICON URL
                String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";

                // LOAD ICON USING GLIDE
                Glide.with(MainActivity.this)
                        .load(iconUrl)
                        .into(weatherIcon);

                // UPDATE UI
                cityNameText.setText(jsonObject.getString("name"));
                temperatureText.setText(String.format("%.0f°", temperature));
                humidityText.setText(String.format("%.0f%%", humidity));

                double windKmh = windSpeed * 3.6;
                windText.setText(String.format("%.0f km/h", windKmh));

                descriptionText.setText(description);

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}
