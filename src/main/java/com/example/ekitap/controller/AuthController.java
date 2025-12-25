package com.example.ekitap.controller;

import com.example.ekitap.entity.RoleName;
import com.example.ekitap.entity.User;
import com.example.ekitap.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            // MySQL İÇİN GARANTİ ÇÖZÜM:
            // E-postayı küçük harfe çevir ve sağındaki/solundaki boşlukları sil
            if (user.getEmail() != null) {
                user.setEmail(user.getEmail().trim().toLowerCase());
            }

            user.setRole(RoleName.ROLE_USER);
            userService.registerUser(user);
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register";
        }
        return "redirect:/auth/login?registered";
    }
}