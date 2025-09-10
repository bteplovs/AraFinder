package data;

public class CulturalContent {
    private int id;
    private String image;
    private String info;
    private String url;

    protected CulturalContent(int id, String image, String info, String url) {
        this.id = id;
        this.image = image;
        this.info = info;
        this.url = url;
    }

    public int getId() {return id;}
    public String getImage() {return image;}
    public String getInfo() {return info;}
    public String getUrl() {return url;}
    public void setInfo(String info) {this.info = info;}
    public void setUrl(String url) {this.url = url;}
    public void setImage(String image) {this.image = image;}

}
