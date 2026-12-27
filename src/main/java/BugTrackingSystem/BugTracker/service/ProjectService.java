package BugTrackingSystem.BugTracker.service;

import java.util.List;

import BugTrackingSystem.BugTracker.entity.Project;

public interface ProjectService {

    Project saveProject(Project project);

    List<Project> getAllProjects();

    Project getProjectById(Long id);

    void deleteProject(Long id);

}