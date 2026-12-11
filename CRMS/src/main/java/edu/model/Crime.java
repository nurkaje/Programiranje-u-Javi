package edu.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.types.ObjectId;

public class Crime {

    @BsonId
    private ObjectId id;
    private String crimeId;
    private String title;
    private CrimeType type;
    private String location;
    private String date;
    private String status;
    private Integer xCoordinate;
    private Integer yCoordinate;

    public Crime() {}

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getCrimeId() {
        return crimeId;
    }

    public void setCrimeId(String crimeId) {
        this.crimeId = crimeId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public CrimeType getType() {
        return type;
    }

    public void setType(CrimeType type) {
        this.type = type;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getxCoordinate() {
        return xCoordinate;
    }

    public void setxCoordinate(Integer xCoordinate) {
        this.xCoordinate = xCoordinate;
    }

    public Integer getyCoordinate() {
        return yCoordinate;
    }

    public void setyCoordinate(Integer yCoordinate) {
        this.yCoordinate = yCoordinate;
    }

    public Crime(String crimeId, String title, CrimeType type, String location, String date, String status, Integer xCoordinate, Integer yCoordinate) {
        this.crimeId = crimeId;
        this.title = title;
        this.type = type;
        this.location = location;
        this.date = date;
        this.status = status;
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;


    }

    @Override
    public String toString() {
        return "Crime{" +
                "id=" + id +
                ", crimeId='" + crimeId + '\'' +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", location='" + location + '\'' +
                ", date='" + date + '\'' +
                ", status='" + status + '\'' +
                ", xCoordinate=" + xCoordinate +
                ", yCoordinate=" + yCoordinate +
                '}';
    }
}