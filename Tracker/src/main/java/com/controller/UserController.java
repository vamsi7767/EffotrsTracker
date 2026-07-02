package com.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.entity.Role;
import com.entity.Status;
import com.entity.User;
import com.service.UserService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Display Registration Form
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {

        model.addAttribute("user", new User());
        model.addAttribute("roles", Role.values());
        model.addAttribute("statuses", Status.values());

        return "register";
    }

    // Save User
    @PostMapping("/save")
    public String saveUser(@Valid @ModelAttribute("user") User user,
                           BindingResult result,
                           Model model) {

        if (result.hasErrors()) {

            model.addAttribute("roles", Role.values());
            model.addAttribute("statuses", Status.values());

            return "register";
        }

        userService.saveUser(user);

        return "redirect:/login";
    }

    // Display All Users
    @GetMapping("/list")
    public String getAllUsers(Model model) {

        model.addAttribute("users", userService.getAllUsers());

        return "users";
    }
}
