package com.example.musiclibrary.song.model;

import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "SongsLibrary")
public class SongsLibrary  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LibraryId")
    private Integer libraryId;

    @Column(name = "SongId", nullable = false)
    private Integer songId;

    @Column(name = "SongName", nullable = false)
    private String songName;

    @Column(name = "MusicDirector")
    private String musicDirector;

    @Column(name = "Singer")
    private String singer;

    @Column(name = "ReleaseDate")
    private LocalDate releaseDate;

    @Column(name = "AlbumName")
    private String albumName;

    @Enumerated(EnumType.STRING)
    @Column(name = "SongType", nullable = false)
    private SongType songType = SongType.FREE;

    @Enumerated(EnumType.STRING)
    @Column(name = "SongStatus", nullable = false)
    private SongStatus songStatus = SongStatus.AVAILABLE;

    // Enums
    public enum SongType {
        FREE, PREMIUM
    }

    public enum SongStatus {
        AVAILABLE, NOTAVAILABLE
    }

	public Integer getLibraryId() {
		return libraryId;
	}

	public void setLibraryId(Integer libraryId) {
		this.libraryId = libraryId;
	}

	public Integer getSongId() {
		return songId;
	}

	public void setSongId(Integer songId) {
		this.songId = songId;
	}

	public String getSongName() {
		return songName;
	}

	public void setSongName(String songName) {
		this.songName = songName;
	}

	public String getMusicDirector() {
		return musicDirector;
	}

	public void setMusicDirector(String musicDirector) {
		this.musicDirector = musicDirector;
	}

	public String getSinger() {
		return singer;
	}

	public void setSinger(String singer) {
		this.singer = singer;
	}

	public LocalDate getReleaseDate() {
		return releaseDate;
	}

	public void setReleaseDate(LocalDate releaseDate) {
		this.releaseDate = releaseDate;
	}

	public String getAlbumName() {
		return albumName;
	}

	public void setAlbumName(String albumName) {
		this.albumName = albumName;
	}

	public SongType getSongType() {
		return songType;
	}

	public void setSongType(SongType songType) {
		this.songType = songType;
	}

	public SongStatus getSongStatus() {
		return songStatus;
	}

	public void setSongStatus(SongStatus songStatus) {
		this.songStatus = songStatus;
	}

	public SongsLibrary(Integer libraryId, Integer songId, String songName, String musicDirector, String singer,
			LocalDate releaseDate, String albumName, SongType songType, SongStatus songStatus) {
		super();
		this.libraryId = libraryId;
		this.songId = songId;
		this.songName = songName;
		this.musicDirector = musicDirector;
		this.singer = singer;
		this.releaseDate = releaseDate;
		this.albumName = albumName;
		this.songType = songType;
		this.songStatus = songStatus;
	}

	public SongsLibrary() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "SongsLibrary [libraryId=" + libraryId + ", songId=" + songId + ", songName=" + songName
				+ ", musicDirector=" + musicDirector + ", singer=" + singer + ", releaseDate=" + releaseDate
				+ ", albumName=" + albumName + ", songType=" + songType + ", songStatus=" + songStatus + "]";
	}

    
}
