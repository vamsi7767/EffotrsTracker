package com.controller;

 

 

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.dto.RejectDto;
import com.service.EffortService;

 

@Controller
@RequestMapping("/manager")
public class ManagerController {

    private final EffortService effortService;

    public ManagerController(EffortService effortService) {
        this.effortService = effortService;
    }

   

    @GetMapping("/approve/{id}")
    public String approve(@PathVariable Long id) {

        effortService.approveEffort(id);

        return "redirect:/manager/dashboard";

    }

    @GetMapping("/reject/{id}")
    public String showRejectPage(@PathVariable Long id,
                                 Model model) {

        model.addAttribute("rejectDto", new RejectDto());

        model.addAttribute("effortId", id);

        return "manager/reject";

    }

    @PostMapping("/reject/{id}")
    public String rejectEffort(@PathVariable Long id,
                               @ModelAttribute RejectDto dto) {

        effortService.rejectEffort(id, dto.getComments());

        return "redirect:/manager/dashboard";

    }
}
