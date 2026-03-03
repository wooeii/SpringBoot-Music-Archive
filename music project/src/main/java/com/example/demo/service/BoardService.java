package com.example.demo.service;

import com.example.demo.dto.SongDTO;
import com.example.demo.entity.SongEntity;
import com.example.demo.repository.BoardRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BoardService {
    private final BoardRepository boardRepository;

    public void save(SongDTO songDTO){
        SongEntity songEntity = SongEntity.toSaveEntity(songDTO);
        boardRepository.save(songEntity);
    }
    public List<SongDTO> findAll(){
        List<SongEntity> songEntityList =boardRepository.findAll();
        List<SongDTO> songDTOList =new ArrayList<>();
        for(SongEntity songEntity : songEntityList){
            songDTOList.add(SongDTO.toSongDTO(songEntity));
        }
        return songDTOList;
    }
    @Transactional
    public void updateHits(Long id){
        boardRepository.updateHits(id);

    }

    public SongDTO findById(Long id) {
        Optional<SongEntity> optionalBoardEntity = boardRepository.findById(id);
        if (optionalBoardEntity.isPresent()){
            SongEntity songEntity = optionalBoardEntity.get();
            return SongDTO.toSongDTO(songEntity);
        }else{
            return null;
        }
    }
    public void delete(Long id){
        boardRepository.deleteById(id);
    }
    @Transactional
    public void update(SongDTO songDTO) {
        SongEntity songEntity = boardRepository.findById(songDTO.getId()).orElseThrow(() ->
                        new IllegalArgumentException("해당 게시글을 찾을 수 없습니다."));
        if (songEntity.getBoardPass().equals(songDTO.getBoardPass())){
            songEntity.update(songDTO);
        }else{
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
    }
    @Transactional
    public List<SongDTO> search(String keyword) {
        List<SongEntity> boardEntities = boardRepository.findByBoardTitleContainingOrderByIdDesc(keyword);
        List<SongDTO> songDTOList = new ArrayList<>();
        for (SongEntity boardEntity : boardEntities) {
            songDTOList.add(SongDTO.toSongDTO(boardEntity));
        }
        return songDTOList;
    }
}
