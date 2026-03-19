package com.oura.search.model;

public class OpenLibraryResponse {
    public java.util.List<Doc> docs;

    public static class Doc {
        public String title;
        public java.util.List<String> author_name;
        public java.util.List<String> isbn;
    }

}
