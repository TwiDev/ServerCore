/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.syncworld;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.entity.mime.content.StringBody;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Client of the web API which stores the worlds.
 */
class WorldApi {
    private static final String API_URL = System.getenv().getOrDefault("SNK_API_URL", "http://localhost:3015") + "/private/world";
    private static final String AUTHORIZATION_KEY = System.getenv().getOrDefault("SNK_API_KEY", "");

    private final HttpClient client = HttpClientBuilder.create().build();

    /**
     * Get the last world of each type.
     */
    JSONObject getLastWorlds() throws IOException {
        return readJson(get(""));
    }

    JSONObject getWorld(String worldId) throws IOException {
        return readJson(get("/" + worldId));
    }

    /**
     * Get the information of a world.
     *
     * @return the world, or null if it does not exist
     */
    JSONObject findWorld(String worldId) throws IOException {
        HttpResponse response = get("/" + worldId);
        JSONObject world = response.getStatusLine().getStatusCode() == 200 ? readJson(response) : null;
        EntityUtils.consumeQuietly(response.getEntity());

        return world;
    }

    void download(String worldId, File destination) throws IOException {
        HttpResponse response = get("/" + worldId + "?download=true");

        try (OutputStream outputStream = new FileOutputStream(destination)) {
            response.getEntity().writeTo(outputStream);
        }
    }

    JSONObject upload(File archive, String type, String about) throws IOException {
        HttpPost request = new HttpPost(API_URL);
        request.addHeader("Authorization", AUTHORIZATION_KEY);
        request.setEntity(MultipartEntityBuilder.create()
                        .addPart("file", new FileBody(archive))
                        .addPart("type", new StringBody(type, ContentType.APPLICATION_JSON))
                        .addPart("source", new StringBody("root", ContentType.APPLICATION_JSON))
                        .addPart("info", new StringBody(about, ContentType.APPLICATION_JSON))
                        .build());

        return readJson(client.execute(request));
    }

    private HttpResponse get(String path) throws IOException {
        HttpGet request = new HttpGet(API_URL + path);
        request.addHeader("Authorization", AUTHORIZATION_KEY);

        return client.execute(request);
    }

    private static JSONObject readJson(HttpResponse response) throws IOException {
        return new JSONObject(EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8));
    }
}
