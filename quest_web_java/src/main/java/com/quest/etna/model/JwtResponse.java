package com.quest.etna.model;

import java.io.Serializable;

public class JwtResponse implements Serializable {
    private static final long serialVersionUID = -8091879091924046844L;
    private final String token;
    private final Integer userId; // Add a field for the user's ID

    public JwtResponse(String token, Integer userId) {
        this.token = token;
        this.userId = userId;
    }

    // Add a getter for the user's ID
    public Integer getUserId() {
        return userId;
    }

    public String getToken() {
        return this.token;
    }
}
