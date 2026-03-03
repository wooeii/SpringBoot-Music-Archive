package com.example.demo.controller;

import com.example.demo.dto.SongDTO;
import com.example.demo.service.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/board")
public class BoardController {
    private final BoardService boardService;
    private final RestTemplate restTemplate;

    // 1. 메인 화면 (리스트 보여주기 + 차트 데이터 보내기)
    @GetMapping("/")
    public String findAll(Model model){
        // 전체 목록
        List<SongDTO> songDTOList = boardService.findAll();
        model.addAttribute("boardList", songDTOList);

        // 🔥 실시간 차트용 데이터 (조회수 높은 순으로 5개만 자르기)
        List<SongDTO> rankList = songDTOList.stream()
                .sorted((a, b) -> b.getBoardHits() - a.getBoardHits()) // 조회수 내림차순
                .limit(5)
                .collect(Collectors.toList());
        model.addAttribute("rankList", rankList);

        return "list"; // templates/list.html 실행
    }

    // 2. 글쓰기 저장 (완료 후 리스트로 돌아옴)
    @PostMapping("/save")
    public String save(SongDTO songDTO){
        boardService.save(songDTO);
        return "redirect:/board/";
    }

    // 3. 글 수정 (완료 후 리스트로 돌아옴)
    @PostMapping("/update")
    public String update(SongDTO songDTO){
        try {
            boardService.update(songDTO);
        } catch (Exception e) {
            // 비번 틀리거나 에러 나도 일단 목록으로
        }
        return "redirect:/board/";
    }

    // 4. 글 삭제 (완료 후 리스트로 돌아옴)
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id){
        boardService.delete(id);
        return "redirect:/board/";
    }

    // 5. 팝업용 데이터 API (상세 정보 줄 때 사용)
    @GetMapping("/api/{id}")
    @ResponseBody
    public SongDTO findByIdApi(@PathVariable Long id) {
        boardService.updateHits(id); // 조회수 +1
        return boardService.findById(id);
    }

    // 6. 노래 검색 API
    @GetMapping("/search")
    @ResponseBody
    public String searchMusic(@RequestParam("q") String query) {
        String url = "https://itunes.apple.com/search?term=" + query + "&entity=song&limit=10&country=KR";
        return restTemplate.getForObject(url, String.class);
    }
    @GetMapping("/searchList")
    public String searchList(@RequestParam("q") String keyword, Model model) {
        List<SongDTO> searchResults = boardService.search(keyword);
        model.addAttribute("boardList", searchResults);
        List<SongDTO> allSongs = boardService.findAll();
        List<SongDTO> rankList = allSongs.stream()
                .sorted((a, b) -> b.getBoardHits() - a.getBoardHits())
                .limit(5)
                .collect(Collectors.toList());
        model.addAttribute("rankList", rankList);
        return "list";
    }
    @GetMapping("/api/list")
    @ResponseBody
    public List<SongDTO> findAllApi() {
        return boardService.findAll(); // HTML 말고 데이터만 싹 다 줌
    }
}