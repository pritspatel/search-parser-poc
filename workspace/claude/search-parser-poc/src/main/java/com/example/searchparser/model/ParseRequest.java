package com.example.searchparser.model;

import jakarta.validation.constraints.NotBlank;

public class ParseRequest {
    @NotBlank(message = "query must not be blank")
    private String query;
    private String language = "en";

    public ParseRequest() {}

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}
