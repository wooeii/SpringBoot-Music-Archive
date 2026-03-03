package com.example.demo.entity;

import com.example.demo.dto.SongDTO;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name= "song_table")

public class SongEntity extends BaseTimeEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String boardWriter;

    @Column
    private String boardPass;

    @Column
    private String boardTitle;

    @Column
    private String boardContents;

    @Column
    private int boardHits;

    @Column
    private String youtubeUrl;

    @Column
    private String artworkUrl;

    public static SongEntity toSaveEntity(SongDTO songDTO){
        SongEntity songEntity = new SongEntity();
        songEntity.boardWriter = songDTO.getBoardWriter();
        songEntity.boardPass = songDTO.getBoardPass();
        songEntity.boardTitle = songDTO.getBoardTitle();
        songEntity.boardContents = songDTO.getBoardContents();
        songEntity.boardHits = 0;
        songEntity.youtubeUrl = songDTO.getYoutubeUrl();
        songEntity.artworkUrl = songDTO.getArtworkUrl();
        return songEntity;
    }

    public void update(SongDTO songDTO) {
        this.boardTitle = songDTO.getBoardTitle();
        this.boardContents = songDTO.getBoardContents();
    }
}
