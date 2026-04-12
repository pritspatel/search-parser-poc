package com.example.searchparser.model;

import lombok.Data;

@Data
public class ParseRequest {
    private String query;
    private String language = "en";
}
