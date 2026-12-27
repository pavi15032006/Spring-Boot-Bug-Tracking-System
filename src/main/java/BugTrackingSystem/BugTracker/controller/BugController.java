
package BugTrackingSystem.BugTracker.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import BugTrackingSystem.BugTracker.entity.Bug;
import BugTrackingSystem.BugTracker.entity.User;
import BugTrackingSystem.BugTracker.enumtype.BugStatus;
import BugTrackingSystem.BugTracker.enumtype.Role;
import BugTrackingSystem.BugTracker.service.BugService;
import BugTrackingSystem.BugTracker.service.ProjectService;
import BugTrackingSystem.BugTracker.service.UserService;

@Controller
public class BugController {

    @Autowired
    private BugService bugService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    // Open Add Bug Page
    @GetMapping("/addBug")
    public String addBug(
            Model model,
            Authentication authentication) {

        User loggedInUser =
                userService.findByEmail(authentication.getName());

        model.addAttribute("bug", new Bug());
        model.addAttribute("projects", projectService.getAllProjects());

        // Only Developers can receive bug assignments
        model.addAttribute("users",
                userService.getUsersByRole(Role.DEVELOPER));

        model.addAttribute("currentRole",
                loggedInUser.getRole().name());

        return "add-bug";
    }

    // Save or Update Bug
    @PostMapping("/saveBug")
    public String saveBug(
            @ModelAttribute Bug submittedBug,
            Authentication authentication) {

        User loggedInUser =
                userService.findByEmail(authentication.getName());

        Role role = loggedInUser.getRole();

        // =========================================
        // REPORT NEW BUG
        // =========================================
        if (submittedBug.getId() == null) {

            if (submittedBug.getAssignedUser() == null ||
                    submittedBug.getAssignedUser().getId() == null) {

                return "redirect:/addBug?error=invalidAssignee";
            }

            User developer = userService.getUserById(
                    submittedBug.getAssignedUser().getId());

            if (developer == null ||
                    developer.getRole() != Role.DEVELOPER) {

                return "redirect:/addBug?error=invalidAssignee";
            }

            submittedBug.setAssignedUser(developer);
            submittedBug.setReportedBy(loggedInUser);

            // Every newly reported bug starts as OPEN
            submittedBug.setStatus(BugStatus.OPEN);

            bugService.saveBug(submittedBug);

            return "redirect:/bugs";
        }

        // =========================================
        // UPDATE EXISTING BUG
        // =========================================
        Bug existingBug =
                bugService.getBugById(submittedBug.getId());

        if (existingBug == null) {
            return "redirect:/bugs?error=accessDenied";
        }

        // =========================================
        // ADMIN: CAN EDIT ALL BUG DETAILS
        // =========================================
        if (role == Role.ADMIN) {

            if (submittedBug.getAssignedUser() == null ||
                    submittedBug.getAssignedUser().getId() == null) {

                return "redirect:/editBug/" + existingBug.getId()
                        + "?error=invalidAssignee";
            }

            User developer = userService.getUserById(
                    submittedBug.getAssignedUser().getId());

            if (developer == null ||
                    developer.getRole() != Role.DEVELOPER) {

                return "redirect:/editBug/" + existingBug.getId()
                        + "?error=invalidAssignee";
            }

            existingBug.setBugTitle(submittedBug.getBugTitle());
            existingBug.setDescription(submittedBug.getDescription());
            existingBug.setPriority(submittedBug.getPriority());
            existingBug.setProject(submittedBug.getProject());
            existingBug.setAssignedUser(developer);
            existingBug.setStatus(submittedBug.getStatus());
        }

        // =========================================
        // DEVELOPER: DIFFERENT PERMISSIONS
        // =========================================
        else if (role == Role.DEVELOPER) {

            // CASE 1: Bug assigned to this Developer
            // Developer can update only its status.
            // This takes priority if they also reported it.
            if (isSameUser(existingBug.getAssignedUser(), loggedInUser)) {

                BugStatus newStatus = submittedBug.getStatus();

                boolean validTransition =
                        (existingBug.getStatus() == BugStatus.OPEN
                                && newStatus == BugStatus.IN_PROGRESS)
                        ||
                        (existingBug.getStatus() == BugStatus.IN_PROGRESS
                                && newStatus == BugStatus.RESOLVED);

                if (!validTransition) {
                    return "redirect:/bugs?error=invalidStatus";
                }

                existingBug.setStatus(newStatus);
            }

            // CASE 2: Bug reported by this Developer
            // Developer can edit title, description and priority.
            else if (isSameUser(existingBug.getReportedBy(), loggedInUser)) {

                existingBug.setBugTitle(submittedBug.getBugTitle());
                existingBug.setDescription(submittedBug.getDescription());
                existingBug.setPriority(submittedBug.getPriority());

                // Preserve project, assigned Developer and status.
            }

            else {
                return "redirect:/bugs?error=accessDenied";
            }
        }

        // =========================================
        // TESTER: CAN EDIT REPORTED BUG DETAILS
        // =========================================
        else if (role == Role.TESTER) {

            if (!isSameUser(existingBug.getReportedBy(), loggedInUser)) {
                return "redirect:/bugs?error=accessDenied";
            }

            existingBug.setBugTitle(submittedBug.getBugTitle());
            existingBug.setDescription(submittedBug.getDescription());
            existingBug.setPriority(submittedBug.getPriority());

            // Preserve project, assigned Developer and status.
        }

        else {
            return "redirect:/bugs?error=accessDenied";
        }

        bugService.saveBug(existingBug);

        return "redirect:/bugs";
    }

    // =========================================
    // VIEW BUGS BASED ON LOGGED-IN USER
    // =========================================
    @GetMapping("/bugs")
    public String viewBugs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BugStatus status,
            Authentication authentication,
            Model model) {

        User loggedInUser =
                userService.findByEmail(authentication.getName());

        List<Bug> bugs = bugService.getAllBugs();

        if (loggedInUser.getRole() == Role.ADMIN) {

            bugs = bugService.getAllBugs();

        } else if (loggedInUser.getRole() == Role.DEVELOPER) {

            // Developer sees assigned bugs and bugs reported by them
            bugs = bugs.stream()
                    .filter(b ->
                            isSameUser(b.getAssignedUser(), loggedInUser)
                            || isSameUser(b.getReportedBy(), loggedInUser))
                    .collect(Collectors.toList());

        } else if (loggedInUser.getRole() == Role.TESTER) {

            bugs = bugs.stream()
                    .filter(b ->
                            isSameUser(b.getReportedBy(), loggedInUser))
                    .collect(Collectors.toList());
        }

        // Search by bug title
        if (keyword != null && !keyword.trim().isEmpty()) {

            String searchKeyword = keyword.trim().toLowerCase();

            bugs = bugs.stream()
                    .filter(b -> b.getBugTitle() != null &&
                            b.getBugTitle().toLowerCase()
                                    .contains(searchKeyword))
                    .collect(Collectors.toList());
        }

        // Filter by status
        if (status != null) {

            bugs = bugs.stream()
                    .filter(b -> b.getStatus() == status)
                    .collect(Collectors.toList());
        }

        model.addAttribute("bugs", bugs);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("currentRole", loggedInUser.getRole().name());

        return "bugs";
    }

    // =========================================
    // DELETE BUG - ADMIN ONLY
    // =========================================
    @GetMapping("/deleteBug/{id}")
    public String deleteBug(@PathVariable Long id) {

        bugService.deleteBug(id);

        return "redirect:/bugs";
    }

    // =========================================
    // EDIT BUG PAGE
    // =========================================
    @GetMapping("/editBug/{id}")
    public String editBug(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        User loggedInUser =
                userService.findByEmail(authentication.getName());

        Bug bug = bugService.getBugById(id);

        if (bug == null || !canEditBug(bug, loggedInUser)) {
            return "redirect:/bugs?error=accessDenied";
        }

        boolean developerAssigned =
                loggedInUser.getRole() == Role.DEVELOPER
                && isSameUser(bug.getAssignedUser(), loggedInUser);

        boolean developerReported =
                loggedInUser.getRole() == Role.DEVELOPER
                && isSameUser(bug.getReportedBy(), loggedInUser)
                && !developerAssigned;

        model.addAttribute("bug", bug);
        model.addAttribute("projects", projectService.getAllProjects());

        model.addAttribute("users",
                userService.getUsersByRole(Role.DEVELOPER));

        model.addAttribute("currentRole", loggedInUser.getRole().name());

        // Used by add-bug.html to display the correct fields
        model.addAttribute("developerCanUpdateStatus", developerAssigned);
        model.addAttribute("developerCanEditDetails", developerReported);

        return "add-bug";
    }

    // =========================================
    // TESTER CLOSES A RESOLVED BUG
    // =========================================
    @PostMapping("/closeBug/{id}")
    public String closeBug(
            @PathVariable Long id,
            Authentication authentication) {

        User loggedInUser =
                userService.findByEmail(authentication.getName());

        Bug bug = bugService.getBugById(id);

        if (bug == null ||
                loggedInUser.getRole() != Role.TESTER ||
                !isSameUser(bug.getReportedBy(), loggedInUser) ||
                bug.getStatus() != BugStatus.RESOLVED) {

            return "redirect:/bugs?error=accessDenied";
        }

        bug.setStatus(BugStatus.CLOSED);
        bugService.saveBug(bug);

        return "redirect:/bugs";
    }

    // =========================================
    // TESTER REOPENS A CLOSED BUG
    // =========================================
    @PostMapping("/reopenBug/{id}")
    public String reopenBug(
            @PathVariable Long id,
            Authentication authentication) {

        User loggedInUser =
                userService.findByEmail(authentication.getName());

        Bug bug = bugService.getBugById(id);

        if (bug == null ||
                loggedInUser.getRole() != Role.TESTER ||
                !isSameUser(bug.getReportedBy(), loggedInUser) ||
                bug.getStatus() != BugStatus.CLOSED) {

            return "redirect:/bugs?error=accessDenied";
        }

        bug.setStatus(BugStatus.OPEN);
        bugService.saveBug(bug);

        return "redirect:/bugs";
    }

    // =========================================
    // CHECK EDIT PERMISSIONS
    // =========================================
    private boolean canEditBug(Bug bug, User user) {

        if (user.getRole() == Role.ADMIN) {
            return true;
        }

        if (user.getRole() == Role.DEVELOPER) {

            // Developer can open edit page for assigned
            // bugs or bugs reported by them.
            return isSameUser(bug.getAssignedUser(), user)
                    || isSameUser(bug.getReportedBy(), user);
        }

        if (user.getRole() == Role.TESTER) {

            return isSameUser(bug.getReportedBy(), user);
        }

        return false;
    }

    // =========================================
    // COMPARE USERS USING DATABASE IDs
    // =========================================
    private boolean isSameUser(User first, User second) {

        return first != null
                && second != null
                && first.getId().equals(second.getId());
    }
}
