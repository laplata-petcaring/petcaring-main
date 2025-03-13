package com.example.petcaring;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class VoteController {
    @GetMapping("/vote")
    public String showVotePage() {
        return "vote";
    }

}
