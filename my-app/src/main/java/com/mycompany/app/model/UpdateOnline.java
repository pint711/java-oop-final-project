
package com.mycompany.app.model;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UpdateOnline {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private UpdateOnline() {}

    // send an HTTP GET request to OpenLibrary.org
    private static JsonNode sendRequest(String url)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("User-Agent",
                        "Kollekt/1.0 (book lookup application)")
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = CLIENT.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("URL: " + url);
        System.out.println("HTTP Status: " + response.statusCode());

        if (response.statusCode() != 200) {
            System.err.println("Response: " + response.body());

            throw new IOException(
                    "Open Library request failed: HTTP "
                    + response.statusCode()
                    + " for URL: " + url
            );
        }

        return MAPPER.readTree(response.body());
    }

    // fetch book information using ISBN
    private static void fetchBookInfo(Book book)
            throws IOException, InterruptedException {

        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }

        // clean ISBN
        String isbn = book.getIsbn()
                .replace("-", "")
                .replace(" ", "")
                .trim();

        if (isbn.isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty.");
        }

        System.out.println("\nFetching ISBN: [" + isbn + "]");

        // Retrieve edition information
        String url = "https://openlibrary.org/isbn/"
                + isbn + ".json";

        JsonNode data = sendRequest(url);

        // Title
        if (data.hasNonNull("title")) {
            book.setTitle(data.get("title").asText());
        }

        // Author(s)
        JsonNode authorsNode = data.path("authors");

        if (authorsNode.isArray()) {
            StringBuilder authors = new StringBuilder();

            for (JsonNode author : authorsNode) {
                String key = author.path("key").asText("");

                if (!key.isEmpty()) {
                    try {
                        JsonNode authorData = sendRequest(
                                "https://openlibrary.org"
                                + key + ".json"
                        );

                        String authorName = authorData.path("name").asText("");

                        if (!authorName.isEmpty()) {
                            if (authors.length() > 0) {
                                authors.append(", ");
                            }
                            authors.append(authorName);
                        }

                    } catch (IOException e) {
                        System.err.println(
                                "Could not retrieve author: " + key
                        );
                    }
                }
            }

            if (authors.length() > 0) {
                book.setAuthor(authors.toString());
            }
        }

        // Genre(s)
        JsonNode subjects = data.path("subjects");

        if (subjects.isArray()) {
            StringBuilder genres = new StringBuilder();

            for (JsonNode subject : subjects) {
                String genre = subject.asText("");

                if (!genre.isEmpty()) {
                    if (genres.length() > 0) {
                        genres.append(", "); // for multiple genres
                    }
                    genres.append(genre);
                }
            }

            if (genres.length() > 0) {
                book.setGenre(genres.toString());
            }
        }

        // Physical book page count
        if (book instanceof Physical physical) {
            JsonNode pages = data.path("number_of_pages");

            if (pages.isNumber()) {
                physical.setPageCount(pages.asInt());
            }
        }
        // Ebook word count, not usually a field in the JSON so may remain 0
        if (book instanceof Ebook ebook && ebook.getWord_count() == 0) {
            JsonNode wordCount = data.path("number_of_words");

            if (wordCount.isNumber()) {
                ebook.setWord_count(wordCount.asInt());
            }
        }

        // Description
        JsonNode works = data.path("works");

        if (works.isArray() && !works.isEmpty()) {
            String workKey = works.get(0)
                    .path("key").asText("");

            if (!workKey.isEmpty()) {
                JsonNode workData = sendRequest(
                        "https://openlibrary.org"
                        + workKey + ".json"
                );

                JsonNode description = workData.path("description");

                if (description.isObject()) {
                    String value = description
                            .path("value").asText("");
                    if (!value.isEmpty()) {
                        book.setDescription(value);
                    }

                } else if (description.isTextual()) {
                    book.setDescription(description.asText());
                }
            }
        }

        System.out.println("Successfully retrieved book information.");
    }

    // create a new book using online information
    public static void create(Book book)
            throws IOException, InterruptedException {

        fetchBookInfo(book);
    }

    // update an existing book using online information
    public static void update(Book book)
            throws IOException, InterruptedException {

        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }

        if (book.getBookId() <= 0) {
            throw new IllegalArgumentException("Invalid book ID.");
        }

        fetchBookInfo(book);
    }
}
