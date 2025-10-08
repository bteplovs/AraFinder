package data.model;

import java.util.Objects;

public class CulturalContent {
    private int id;
    private String image;
    private String info;
    private String url;

    public CulturalContent(int id, String image, String info, String url) {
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

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof CulturalContent that)) return false;
        return id == that.id && Objects.equals(image, that.image) && Objects.equals(info, that.info) && Objects.equals(url, that.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, image, info, url);
    }

    @Override
    public String toString() {
        return "CulturalContent{" +
                "id=" + id +
                ", image='" + image + '\'' +
                ", info='" + info + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
