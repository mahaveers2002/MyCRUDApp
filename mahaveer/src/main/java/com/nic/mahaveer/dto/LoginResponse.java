package com.nic.mahaveer.dto;

public class LoginResponse {
    private String jwtToken;

    // Default constructor
    public LoginResponse() {
    }

    // Parameterized constructor
    public LoginResponse(String jwtToken) {
        this.jwtToken = jwtToken;
    }

    // Getter and Setter
    public String getJwtToken() {
        return jwtToken;
    }

    public void setJwtToken(String jwtToken) {
        this.jwtToken = jwtToken;
    }
}
