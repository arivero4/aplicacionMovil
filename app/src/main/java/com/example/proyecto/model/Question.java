package com.example.proyecto.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Question implements Serializable {
    @SerializedName("id")
    private Long id;
    
    @SerializedName("text")
    private String text;
    
    @SerializedName("options")
    private List<Option> options;

    public Question(Long id, String text, List<Option> options) {
        this.id = id;
        this.text = text;
        this.options = options;
    }

    public Long getId() { return id; }
    public String getText() { return text; }
    public List<Option> getOptions() { return options; }
}
