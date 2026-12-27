package BugTrackingSystem.BugTracker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import BugTrackingSystem.BugTracker.enumtype.BugStatus;
import BugTrackingSystem.BugTracker.service.BugService;
import BugTrackingSystem.BugTracker.service.ProjectService;
import BugTrackingSystem.BugTracker.service.UserService;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private BugService bugService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        // Total Counts
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalProjects", projectService.getAllProjects().size());
        model.addAttribute("totalBugs", bugService.getAllBugs().size());

        // Bug Status Counts
        model.addAttribute("openBugs",
                bugService.countByStatus(BugStatus.OPEN));

        model.addAttribute("inProgressBugs",
                bugService.countByStatus(BugStatus.IN_PROGRESS));

        model.addAttribute("resolvedBugs",
                bugService.countByStatus(BugStatus.RESOLVED));

        model.addAttribute("closedBugs",
                bugService.countByStatus(BugStatus.CLOSED));

        return "dashboard";
    }
}