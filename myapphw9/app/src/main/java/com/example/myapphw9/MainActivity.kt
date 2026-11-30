package com.example.myapphw9

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private val apiKey = "75d7121851f910aa4352d689963d2187"

    private val cities = arrayOf(
        "Taipei",
        "New Taipei",
        "Taoyuan",
        "Hsinchu",
        "Miaoli",
        "Taichung",
        "Changhua",
        "Nantou",
        "Yunlin",
        "Chiayi",
        "Tainan",
        "Kaohsiung",
        "Pingtung",
        "Yilan",
        "Hualien",
        "Taitung",
        "Keelung",
        "Penghu",
        "Jingmen",
        "Lianjiang",
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val citySpinner: Spinner = findViewById(R.id.citySpinner)
        val getWeatherButton: Button = findViewById(R.id.getWeatherButton)

        val adapter = ArrayAdapter(this, R.layout.spinner_item, cities)
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        citySpinner.adapter = adapter

        getWeatherButton.setOnClickListener {
            val selectedCity = citySpinner.selectedItem.toString()
            fetchWeather(selectedCity)
        }
    }

    private fun fetchWeather(cityName: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val encodedCity = URLEncoder.encode(cityName, "UTF-8")
                val urlString = "https://api.openweathermap.org/data/2.5/weather?q=$encodedCity&appid=$apiKey&units=metric"
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(responseText)
                    val main = json.getJSONObject("main")
                    val temp = main.getDouble("temp")
                    val humidity = main.getInt("humidity")

                    withContext(Dispatchers.Main) {
                        showWeatherDialog(cityName, temp, humidity)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Error code: $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Failed to load weather: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showWeatherDialog(cityName: String, temp: Double, humidity: Int) {
        AlertDialog.Builder(this)
            .setTitle("Current Weather")
            .setMessage("City: $cityName\nTemperature: $temp°C\nHumidity: $humidity%")
            .setPositiveButton("OK", null)
            .show()
    }
}
