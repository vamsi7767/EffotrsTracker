package com.controller;

 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.dto.LoginRequest;
import com.entity.Role;
import com.entity.User;
import com.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {

        model.addAttribute("loginRequest", new LoginRequest());

        return "login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute LoginRequest loginRequest,
                        BindingResult result,
                        HttpSession session,
                        Model model) {

        if (result.hasErrors()) {
            return "login";
        }

        try {

            User user = userService.authenticate(
                    loginRequest.getEmail(),
                    loginRequest.getPassword());

            session.setAttribute("loggedInUser", user);

            if (user.getRole() == Role.ADMIN) {
                return "redirect:/admin/dashboard";
            }

            if (user.getRole() == Role.MANAGER) {
                return "redirect:/manager/dashboard";
            }

            return "redirect:/employee/dashboard";

        } catch (Exception ex) {

            model.addAttribute("error", ex.getMessage());

            return "login";
        }

    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }

}
