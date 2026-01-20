package com.quest.etna.response;

public class ImageResponse {
    private Integer id;
    private String name;
    private String path;
    private String status;

    // Constructeur, getters et setters

    public ImageResponse(Integer id, String name, String path, String status) {
        this.id = id;
        this.name = name;
        this.path = path;
        this.status = status;
    }

    // Getters et setters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
