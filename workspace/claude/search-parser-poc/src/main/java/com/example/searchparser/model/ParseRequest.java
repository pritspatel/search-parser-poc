package com.example.searchparser.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ParseRequest {
    @NotBlank(message = "query must not be blank")
    private String query;
    private String language = "en";
}
