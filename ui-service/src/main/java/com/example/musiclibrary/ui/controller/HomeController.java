package com.example.musiclibrary.ui.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("appName", "Music Library");
        return "home"; // maps to /WEB-INF/views/home.jsp
    }
    
    
}

