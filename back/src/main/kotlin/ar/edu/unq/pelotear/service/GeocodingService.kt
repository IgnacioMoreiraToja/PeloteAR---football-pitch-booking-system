package ar.edu.unq.pelotear.service

interface GeocodingService {
    fun getAddressFromCoordinates(latitude: Double, longitude: Double): String
}