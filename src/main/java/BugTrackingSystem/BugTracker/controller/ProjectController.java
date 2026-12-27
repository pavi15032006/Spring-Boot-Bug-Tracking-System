package BugTrackingSystem.BugTracker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import BugTrackingSystem.BugTracker.entity.Project;
import BugTrackingSystem.BugTracker.service.ProjectService;

@Controller
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping("/addProject")
    public String addProject(Model model) {

        model.addAttribute("project", new Project());

        return "add-project";
    }

    @PostMapping("/saveProject")
    public String saveProject(@ModelAttribute Project project) {

        projectService.saveProject(project);

        return "redirect:/projects";
    }

    @GetMapping("/projects")
    public String viewProjects(Model model) {

        model.addAttribute("projects", projectService.getAllProjects());

        return "projects";
    }

    @GetMapping("/deleteProject/{id}")
    public String deleteProject(@PathVariable Long id) {

        projectService.deleteProject(id);

        return "redirect:/projects";
    }

    @GetMapping("/editProject/{id}")
    public String editProject(@PathVariable Long id, Model model) {

        Project project = projectService.getProjectById(id);

        model.addAttribute("project", project);

        return "add-project";
    }

}