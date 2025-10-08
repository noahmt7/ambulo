package org.example.models;

public class Badge {

    private int id;
    private String title;
    private String description;
    private String imageName;

    public Badge(int id, String title, String description, String imageName) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imageName = imageName;
    }

    public int getId() {return id;}
    public String getTitle() {return title;}
    public String getDescription() {return description;}
    public String getImageName() {return imageName;}

}
