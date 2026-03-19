package com.oura.search.engine;

import com.google.gson.Gson;
import com.oura.search.model.Book;
import com.oura.search.model.GoogleBooksResponse;
import com.oura.search.model.OpenLibraryResponse;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ApiSearchEngine {
    public List<Book> searchInBothApis(String query) {
        String cleanQuery = query.replace(" ", "+");

        CompletableFuture<List<Book>> googleTask = CompletableFuture.supplyAsync(() -> searchGoogleBooks(cleanQuery));

        CompletableFuture<List<Book>> openLibraryTask = CompletableFuture.supplyAsync(() -> searchOpenLibrary(cleanQuery));

        List<Book> combinedResults = new ArrayList<>();
        try {
            List<Book> googleResults = googleTask.get();
            List<Book> openLibraryResults = openLibraryTask.get();

            combinedResults.addAll(googleResults);
            combinedResults.addAll(openLibraryResults);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
        return combinedResults;
    }

    private List<Book> searchGoogleBooks(String query) {
        List<Book> foundBooks = new ArrayList<>();
        try {
            URL url = new URI("https://www.googleapis.com/books/v1/volumes?q=" + query + "&maxResults=3").toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
            int responseCode = conn.getResponseCode();

            if (responseCode == 429) {
                System.out.println("Google Books: Rate limit exceeded.");
                return foundBooks;
            } else if (responseCode != 200) {
                System.out.println("Google Books: Error: " + responseCode);
                return foundBooks;
            }

            GoogleBooksResponse response;
            try (InputStreamReader reader = new InputStreamReader(conn.getInputStream())) {
                Gson gson = new Gson();
                response = gson.fromJson(reader, GoogleBooksResponse.class);
            }

            if (response.items != null) {
                for (GoogleBooksResponse.Item item : response.items) {
                    if (item.volumeInfo != null) {
                        String title = item.volumeInfo.title;

                        String author = (item.volumeInfo.authors
                                != null && !item.volumeInfo.authors.isEmpty())
                                ? item.volumeInfo.authors.getFirst()
                                : "Unknown Author";

                        String isbn = null;
                        if (item.volumeInfo.industryIdentifiers != null && !item.volumeInfo.industryIdentifiers.isEmpty()) {
                            isbn = item.volumeInfo.industryIdentifiers.getFirst().identifier;
                        }

                        foundBooks.add(new Book("[Google] " + title, author, isbn));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error in Google Books: " + e.getMessage());
        }

        return foundBooks;
    }

    private List<Book> searchOpenLibrary(String query) {
        List<Book> foundBooks = new ArrayList<>();
        try {
            URL url = new URI("https://openlibrary.org/search.json?q=" + query + "&limit=3").toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            OpenLibraryResponse response;
            try (InputStreamReader reader = new InputStreamReader(conn.getInputStream())) {
                Gson gson = new Gson();
                response = gson.fromJson(reader, OpenLibraryResponse.class);
            }

            if (response.docs != null) {
                for (OpenLibraryResponse.Doc doc : response.docs) {
                    String title = doc.title;

                    String author = (doc.author_name != null
                            && !doc.author_name.isEmpty())
                            ? doc.author_name.getFirst()
                            : "Unknown Author";

                    String isbn = null;
                    if (doc.isbn != null && !doc.isbn.isEmpty()) {
                        isbn = doc.isbn.getFirst();
                    }
                    foundBooks.add(new Book("[OpenLib] " + title, author, isbn));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in Open Library: " + e.getMessage());
        }
        return foundBooks;
    }
}
