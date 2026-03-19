package com.oura.search;

import com.oura.search.engine.ApiSearchEngine;
import com.oura.search.model.Book;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ApiSearchEngine engine = new ApiSearchEngine();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("    Global Book Search Engine (APIs)    ");
        System.out.println("=========================================");
        System.out.print("Enter a topic or title to search: ");

        String query = scanner.nextLine();

        System.out.println("\nSearching in Google Books and Open Library simultaneously...");
        long startTime = System.currentTimeMillis();

        List<Book> results = engine.searchInBothApis(query);

        System.out.println("\n--- Results (" + results.size() + ") ---");

        if (results.isEmpty()) {
            System.out.println("No results found.");
        } else {
            for (Book book : results) {
                System.out.println(book.toString());
            }
        }

        System.out.println("\nTime taken: " + (System.currentTimeMillis() - startTime) + "ms");
        scanner.close();
    }
}
