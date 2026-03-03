package com.example.demo.dto;

import java.time.format.DateTimeFormatter;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import com.example.demo.entity.SongEntity;
import java.time.LocalDateTime;

@Setter
@Getter
@ToString
public class SongDTO {
    private long id;
    private String boardWriter;
    private String boardPass;
    private String updatePass;
    private String boardTitle;
    private String boardContents;
    private int boardHits;
    private String boardCreatedAt;
    private String youtubeUrl;
    private String artworkUrl;
    private String dataFormat(LocalDateTime date){
        if (date == null){
            return null;
        }
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public static SongDTO toSongDTO(SongEntity songEntity){
        SongDTO songDTO = new SongDTO();
        songDTO.setId(songEntity.getId());
        songDTO.setBoardWriter(songEntity.getBoardWriter());
        songDTO.setBoardTitle(songEntity.getBoardTitle());
        songDTO.setBoardPass(songEntity.getBoardPass());
        songDTO.setBoardContents(songEntity.getBoardContents());
        songDTO.setBoardHits(songEntity.getBoardHits());
        songDTO.setBoardCreatedAt(songDTO.dataFormat(songEntity.getCreatedAt()));
        songDTO.setYoutubeUrl(songEntity.getYoutubeUrl());
        songDTO.setArtworkUrl(songEntity.getArtworkUrl());
        return songDTO;
    }
}