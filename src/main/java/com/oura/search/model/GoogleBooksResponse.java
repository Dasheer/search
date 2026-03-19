package com.oura.search.model;

import java.util.List;

public class GoogleBooksResponse {
    public List<Item> items;

    public static class Item {
        public VolumeInfo volumeInfo;
    }

    public static class VolumeInfo {
        public String title;
        public List<String> authors;
        public List<IndustryIdentifier> industryIdentifiers;
    }

    public static class IndustryIdentifier {
        public String type;
        public String identifier;
    }
}
