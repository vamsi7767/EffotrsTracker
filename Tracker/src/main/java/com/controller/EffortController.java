package com.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.dto.EffortDto;
import com.entity.Effort;
import com.entity.User;
import com.service.EffortService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/employee/efforts")
public class EffortController {

	private final EffortService effortService;

	public EffortController(EffortService effortService) {
		this.effortService = effortService;
	}

	@GetMapping("/add")
	public String showAddEffortPage(Model model) {

		model.addAttribute("effortDto", new EffortDto());

		return "efforts/add";
	}

	@PostMapping("/save")
	public String saveEffort(@Valid @ModelAttribute("effortDto") EffortDto effortDto,
	                         BindingResult result,
	                         HttpSession session,
	                         Model model) {

	    if (result.hasErrors()) {
	        return "efforts/add";
	    }

	    User user = (User) session.getAttribute("loggedInUser");

	    effortService.saveEffort(effortDto,user);

	    return "redirect:/employee/efforts";

	}

	@GetMapping
	public String viewMyEfforts(HttpSession session, Model model) {

		User user = (User) session.getAttribute("loggedInUser");

		model.addAttribute("efforts", effortService.getMyEfforts(user));

		return "efforts/list";
	}
	
	@GetMapping("/delete/{id}")
	public String deleteEffort(@PathVariable Long id,
	                           HttpSession session) {

	    User user = (User) session.getAttribute("loggedInUser");

	    effortService.deleteEffort(id, user);

	    return "redirect:/employee/efforts";
	}
	
	@GetMapping("/edit/{id}")
	public String editEffort(@PathVariable Long id,
	                         HttpSession session,
	                         Model model) {

	    User user = (User) session.getAttribute("loggedInUser");

	    Effort effort = effortService.getEffortById(id, user);

	    EffortDto dto = new EffortDto();

	    dto.setWorkDate(effort.getWorkDate());
	    dto.setStartTime(effort.getStartTime());
	    dto.setEndTime(effort.getEndTime());
	    dto.setDescription(effort.getDescription());
	    dto.setReason(effort.getReason());

	    model.addAttribute("effortDto", dto);
	    model.addAttribute("editId", id);

	    return "efforts/add";
	}

	@PostMapping("/update/{id}")
	public String updateEffort(@PathVariable Long id,
	                           @ModelAttribute EffortDto dto,
	                           HttpSession session) {

	    User user = (User) session.getAttribute("loggedInUser");

	    effortService.updateEffort(id, dto, user);

	    return "redirect:/employee/efforts";
	}
	
	

}
