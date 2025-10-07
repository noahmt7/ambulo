package org.example.models;

public class Sighting {

    private int id;
    private String vernacularName;
    private String teReoTranslation;
    private String scientificName;

    public Sighting(int id, String vernacularName, String scientificName, String teReoTranslation) {
        this.id = id;
        this.vernacularName = vernacularName;
        this.scientificName = scientificName;
        this.teReoTranslation = teReoTranslation;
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
        return String.format("Sighting: [id:%s] [vernacular:%s] [scientific:%s] [te_reo:%s]", id, vernacularName, scientificName, teReoTranslation);
    }
}
