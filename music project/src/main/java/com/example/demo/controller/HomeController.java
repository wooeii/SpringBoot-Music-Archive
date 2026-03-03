package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String index() {
        // "index" html을 보여주는 게 아니라, "/board/" 주소로 강제 이동(Redirect) 시킴
        return "redirect:/board/";
    }
}