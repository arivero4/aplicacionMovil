package com.example.proyecto.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Option implements Serializable {
    @SerializedName("id")
    private Long id;
    
    @SerializedName("text")
    private String text;

    public Option(Long id, String text) {
        this.id = id;
        this.text = text;
    }

    public Long getId() { return id; }
    public String getText() { return text; }
}
