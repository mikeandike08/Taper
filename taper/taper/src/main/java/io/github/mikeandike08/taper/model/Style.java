package io.github.mikeandike08.taper.model;

import io.github.mikeandike08.taper.constants.StyleConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Style {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true, nullable=false, length=StyleConstants.STYLE_MAX_CHARACTER_LENGTH)
    private String name; // The name of the style (ex. Fade)

    protected Style(){}

    public Style(String name){
        this.name = name.trim().toLowerCase();
    }

    public String getName(){
        return name;
    }

    public Long getId() {return id;}
}
