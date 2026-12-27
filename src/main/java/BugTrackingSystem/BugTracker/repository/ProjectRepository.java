package BugTrackingSystem.BugTracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import BugTrackingSystem.BugTracker.entity.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {

}