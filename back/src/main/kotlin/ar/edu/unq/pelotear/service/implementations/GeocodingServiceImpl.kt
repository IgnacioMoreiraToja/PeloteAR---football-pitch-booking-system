package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.service.GeocodingService
import java.net.HttpURLConnection
import java.net.URL
import java.io.InputStreamReader
import com.google.gson.JsonParser
import org.springframework.stereotype.Service

@Service
class GeocodingServiceImpl : GeocodingService {

    override fun getAddressFromCoordinates(latitude: Double, longitude: Double): String {
        val apiKey = System.getenv("GOOGLE_API_KEY")
            ?: throw IllegalStateException("Falta la variable de entorno GOOGLE_API_KEY")

        val url =
            URL("https://maps.googleapis.com/maps/api/geocode/json?latlng=$latitude,$longitude&key=$apiKey")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
        }

        val response = connection.inputStream.bufferedReader().use { it.readText() }
        val json    = JsonParser.parseString(response).asJsonObject
        val results = json.getAsJsonArray("results")

        // ——— ¡Chequeo de longitud antes de acceder! ———
        if (results == null || results.size() == 0) {
            return "Dirección no disponible"
        }

        return results[0]
            .asJsonObject
            .get("formatted_address")
            .asString
    }
}