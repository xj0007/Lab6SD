package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        String message = "จิรภัทร สีสาร";
        String studentId = "673380574-5";
        model.addAttribute("message", message);
        model.addAttribute("studentId", studentId);
        return "home";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("intro", "สวัสดีค่ะ ดิฉันชื่อ จิรภัทร สีสาร รหัสนักศึกษา 673380574-5 " +
                "กำลังศึกษาในสาขา Computer Science(CS/KKU() วิชา Principles of Software Design");
        return "about";
    }
}