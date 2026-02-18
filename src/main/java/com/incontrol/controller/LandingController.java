package com.incontrol.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class LandingController {

    @GetMapping("/landing")
    public String landing() {
        return "landing";
    }

    @GetMapping("/")
    public String root(Principal principal) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        return "redirect:/landing";
    }
}
