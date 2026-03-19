package com.oura.search.engine;

import com.oura.search.model.Document;

import java.util.*;

public class SearchEngine {
    private Map<String, Set<Document>> invertedIndex;
    private List<Document> allDocuments;

    public SearchEngine() {
        this.invertedIndex = new HashMap<>();
        this.allDocuments = new ArrayList<>();
    }

    public void indexDocument(Document document) {
        allDocuments.add(document);

        String[] words = document.getContent().toLowerCase().split("\\W+");

        for (String word : words) {
            if (word.isEmpty()) continue;

            invertedIndex.putIfAbsent(word, new HashSet<>());

            invertedIndex.get(word).add(document);
        }
    }

    public Set<Document> searchWord(String query) {
        String cleanQuery = query.toLowerCase().trim();
        return invertedIndex.getOrDefault(cleanQuery, Collections.emptySet());
    }

    public Set<Document> search(String query) {
        String[] words = query.toLowerCase().split("\\W+");
        if (words.length == 0) return Collections.emptySet();

        Set<Document> result = new HashSet<>(searchWord(words[0]));

        for (int i = 1; i < words.length; i++) {
            Set<Document> docsForNextWord = searchWord(words[i]);
            result.retainAll(docsForNextWord);
        }
        return result;
    }
}
