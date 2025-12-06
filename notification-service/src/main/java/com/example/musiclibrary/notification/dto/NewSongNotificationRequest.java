// notification-serv/src/main/java/com/example/musiclibrary/notification/dto/NewSongNotificationRequest.java
package com.example.musiclibrary.notification.dto;

public class NewSongNotificationRequest {

    private String songName;
    private String artist;

    public String getSongName() {
        return songName;
    }
    public void setSongName(String songName) {
        this.songName = songName;
    }
    public String getArtist() {
        return artist;
    }
    public void setArtist(String artist) {
        this.artist = artist;
    }
}
