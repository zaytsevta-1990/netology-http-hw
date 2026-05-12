package ru.netology.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class NasaDownloadMain {
    private static final String API_URL = "https://api.nasa.gov/planetary/apod?api_key=";

    public static void main(String[] args) {
        if (args.length == 0) {
            throw new IllegalArgumentException("NASA API key is required as the first argument");
        }

        String apiKey = args[0];
        ObjectMapper mapper = new ObjectMapper();

        try (CloseableHttpClient httpClient = createHttpClient()) {
            HttpGet apiRequest = new HttpGet(API_URL + apiKey);

            try (CloseableHttpResponse apiResponse = httpClient.execute(apiRequest)) {
                String json = EntityUtils.toString(apiResponse.getEntity());
                NasaResponse nasaResponse = mapper.readValue(json, NasaResponse.class);
                String fileUrl = nasaResponse.getUrl();
                String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);

                HttpGet fileRequest = new HttpGet(fileUrl);
                try (CloseableHttpResponse fileResponse = httpClient.execute(fileRequest)) {
                    byte[] bytes = EntityUtils.toByteArray(fileResponse.getEntity());
                    Files.write(Path.of(fileName), bytes);
                    System.out.println("Saved file: " + fileName);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to download NASA file", e);
        }
    }

    private static CloseableHttpClient createHttpClient() {
        return HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(false)
                        .build())
                .build();
    }
}
