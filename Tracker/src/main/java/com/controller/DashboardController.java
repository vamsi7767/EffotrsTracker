package com.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.entity.User;
import com.service.EffortService;

import jakarta.servlet.http.HttpSession;

@Controller
public class DashboardController {

    private final EffortService effortService;

    public DashboardController(EffortService effortService) {
        this.effortService = effortService;
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/manager/dashboard")
    public String dashboard(Model model) {

        model.addAttribute(
                "pendingEfforts",
                effortService.getPendingEfforts());

        return "manager/dashboard";

    }

    @GetMapping("/employee/dashboard")
    public String employeeDashboard(HttpSession session,
                                    Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        model.addAttribute("user", user);

        model.addAttribute("todayHours",
                effortService.getTodayHours(user));

        model.addAttribute("weeklyHours",
                effortService.getWeeklyHours(user));

        model.addAttribute("pendingCount",
                effortService.getPendingCount(user));

        model.addAttribute("approvedCount",
                effortService.getApprovedCount(user));

        model.addAttribute("rejectedCount",
                effortService.getRejectedCount(user));

        model.addAttribute("totalEfforts",
                effortService.getTotalEfforts(user));

        model.addAttribute("recentEfforts",
                effortService.getRecentEfforts(user));

        return "employee/dashboard";
    }
}