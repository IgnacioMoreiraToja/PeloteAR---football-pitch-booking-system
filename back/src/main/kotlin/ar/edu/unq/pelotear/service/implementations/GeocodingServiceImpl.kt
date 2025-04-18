package ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.service.GeocodingService
import java.net.HttpURLConnection
import java.net.URL
import java.io.InputStreamReader
import com.google.gson.JsonParser
import org.springframework.stereotype.Service

@Service
class GeocodingServiceImpl : GeocodingService {

    override fun getAddressFromCoordinates(latitude: Double, longitude: Double): String {
        val apiKey = "AIzaSyCfp3bbr6XF-oUFvfoefuEyBKaWr0CYnN4"
        val urlString = "https://maps.googleapis.com/maps/api/geocode/json?latlng=$latitude,$longitude&key=$apiKey"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"

        val inputStreamReader = InputStreamReader(connection.inputStream)
        val response = inputStreamReader.readText()

        // Parse the response to extract the address
        val jsonObject = JsonParser.parseString(response).asJsonObject
        val results = jsonObject.getAsJsonArray("results")
        val address = results[0].asJsonObject.get("formatted_address").asString

        return address
    }
}