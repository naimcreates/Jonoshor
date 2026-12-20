package com.example.Jonossor.dto;

import com.example.Jonossor.model.enums.SourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SourceRequest {
    @NotBlank(message = "Source name is required.") @Size(max = 200, message = "Source name must be at most 200 characters.")
    private String name;
    @NotBlank(message = "Source URL is required.") @Size(max = 2048, message = "Source URL is too long.")
    private String url;
    private SourceType type;

    public SourceRequest() { }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public SourceType getType() { return type; }
    public void setType(SourceType type) { this.type = type; }
}
