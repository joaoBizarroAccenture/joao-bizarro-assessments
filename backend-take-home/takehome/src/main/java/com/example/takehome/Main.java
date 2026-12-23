package com.example.takehome;

import java.util.ArrayList;
import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;

public class Main {


    private static final String AUTHOR_HISTORY_URL = "https://jsonmock.hackerrank.com/api/article_users?username=";
    private static final String AUTHOR_ARTICLES_URL = "https://jsonmock.hackerrank.com/api/articles?author=";

    private static final HttpClient httpClient = HttpClient.newHttpClient();

    public static List<String> getAuthorHistory(String author) {
        List<String> history = new ArrayList<>();
        String encodedAuthor = URLEncoder.encode(author, StandardCharsets.UTF_8);
        String urlAuthorHistory = AUTHOR_HISTORY_URL + encodedAuthor;

        JsonObject authorResponse = get(urlAuthorHistory);

        if (authorResponse != null) {
            if (authorResponse.has("data")) {
                //get about from the "data" array
                JsonArray dataArray = authorResponse.getAsJsonArray("data");
                if (dataArray.size() > 0) {
                    JsonObject authorData = dataArray.get(0).getAsJsonObject();
                    if (authorData.has("about")) {
                        history.add(authorData.get("about").getAsString());
                    }
                }
            }

        }

        int totalPages = 1;
        int page = 1;
        do {
            String urlArticlesPage = AUTHOR_ARTICLES_URL + encodedAuthor + "&page=" + page;
            JsonObject authorResponsePage = get(urlArticlesPage);

            if (authorResponsePage != null) {
                totalPages = authorResponsePage.get("total_pages").getAsInt();
                //the number of pages returned is in total iterate and fetch title andv story_title and add it to history if not null
                if (authorResponsePage.has("data")) {
                    JsonArray articlesArray = authorResponsePage.getAsJsonArray("data");
                    for (int i = 0; i < articlesArray.size(); i++) {
                        JsonObject article = articlesArray.get(i).getAsJsonObject();
                        if (article.has("title") && !article.get("title").isJsonNull()) {
                            history.add(article.get("title").getAsString());
                        }
                        if (article.has("story_title") && !article.get("story_title").isJsonNull()) {
                            history.add(article.get("story_title").getAsString());
                        }
                    }
                }
            }
            page++;
        } while (page <= totalPages);

        return history;
    }

    private static JsonObject get(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(java.net.URI.create(url))
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return JsonParser.parseString(response.body()).getAsJsonObject();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        List<String> history = getAuthorHistory("epaga");
        for (String entry : history) {
            System.out.println(entry);
        }
    }
}