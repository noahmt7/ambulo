package org.example.models;

public class Badge {

    /**
     * id - The id of the badge (when stored in the DB)
     * title - The title/name of the badge
     * description - The description of how a badge is obtained
     * imageName - The name of the image which the badge is associated with
     **/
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
