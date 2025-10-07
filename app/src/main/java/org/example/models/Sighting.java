package org.example.models;

public class Sighting {

    private int id;
    private String vernacularName;
    private String teReoTranslation;
    private String scientificName;

    public Sighting(int id, String vernacularName, String teReoTranslation, String scientificName) {
        this.id = id;
        this.vernacularName = vernacularName;
        this.teReoTranslation = teReoTranslation;
        this.scientificName = scientificName;
    }

    public int getId() {return id;}
    public String getVernacularName() {return vernacularName;}
    public String getTeReoTranslation() {return teReoTranslation;}
    public String getScientificName() {return scientificName;}

    public void setId(int id) {this.id = id;}
    public void setVernacularName(String vernacularName) {this.vernacularName = vernacularName;}
    public void setTeReoTranslation(String teReoTranslation) {this.teReoTranslation = teReoTranslation;}
    public void setScientificName(String scientificName) {this.scientificName = scientificName;}

    @Override
    public String toString() {
        return "Sighting: " + id + " " + vernacularName + " " + teReoTranslation + " " + scientificName;
    }
}
