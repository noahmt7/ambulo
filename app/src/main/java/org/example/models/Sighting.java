package org.example.models;

public class Sighting {

    private int id;
    private String vernacularName;
    private String teReoTranslation;

    Sighting(int id, String vernacularName, String scientificName, String teReoTranslation) {
        this.id = id;
        this.vernacularName = vernacularName;
        this.teReoTranslation = teReoTranslation;
    }

    public int getId() {return id;}
    public String getVernacularName() {return vernacularName;}
    public String getTeReoTranslation() {return teReoTranslation;}

    public void setId(int id) {this.id = id;}
    public void setVernacularName(String vernacularName) {this.vernacularName = vernacularName;}
    public void setTeReoTranslation(String teReoTranslation) {this.teReoTranslation = teReoTranslation;}

}
