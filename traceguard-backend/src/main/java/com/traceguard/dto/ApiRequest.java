package com.traceguard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ApiRequest {
    @NotBlank @Size(max=100)
    private String name;
    @NotBlank @Size(max=1000)
    private String url;
    @Pattern(regexp="GET", message="Only GET requests are supported in this starter version")
    private String method = "GET";

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
}
