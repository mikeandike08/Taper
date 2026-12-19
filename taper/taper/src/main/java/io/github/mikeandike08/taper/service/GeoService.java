package io.github.mikeandike08.taper.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;

import io.github.mikeandike08.taper.exceptions.GeoServiceUnavailableException;
import io.github.mikeandike08.taper.exceptions.ZipNotFoundException;

import io.github.mikeandike08.taper.dto.Coordinates;

public class GeoService {

    /**
     * Pass in a zipcode and get the coordinates back of that zipcode.
     * @param zipCode The zipcode of the area you want to search
     * @param countryCode The country code that you want to search, (us)
     * @return (Coordinates) returns ["lat": ..., "lng": ....]
     */
    public Coordinates getCoordinates(String zipCode, String countryCode) {
        String url = String.format("https://nominatim.openstreetmap.org/search?postalcode=%s&country=%s", zipCode, countryCode); // 1 since we're only supporting america for now

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(url))
                                .header("User-Agent", "TaperBackend/1.0")
                                .GET()
                                .build();

        try{
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Check if OpenStreet did not succeed
            if (response.statusCode() != 200){
                // Throw an exception
                throw new GeoServiceUnavailableException("Geo Service is unavailable: " + response.statusCode());
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.body());

            if (root.isArray() && !root.isEmpty()) {
                JsonNode firstResult = root.get(0);
                double lat = firstResult.get("lat").asDouble();
                double lng = firstResult.get("lon").asDouble();
                return new Coordinates(lat, lng);
        }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GeoServiceUnavailableException("Geo Service is unavailable", e);
        } catch (IOException e) {
            throw new GeoServiceUnavailableException("Geo Service is unavailable", e);
        } 
    
        throw new ZipNotFoundException("Coordinates not found for ZIP: " + zipCode);
    }
}
