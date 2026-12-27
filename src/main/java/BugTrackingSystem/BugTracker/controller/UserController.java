package BugTrackingSystem.BugTracker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import BugTrackingSystem.BugTracker.entity.User;
import BugTrackingSystem.BugTracker.service.UserService;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    // Redirect to Dashboard
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/addUser")
    public String addUser(Model model) {

        model.addAttribute("user", new User());

        return "add-user";
    }

    @PostMapping("/saveUser")
    public String saveUser(@ModelAttribute User user, Model model) {

        User existingUser = userService.findByEmail(user.getEmail());

        // Check duplicate email only if it belongs to another user
        if (existingUser != null && !existingUser.getId().equals(user.getId())) {

            model.addAttribute("message", "Email already exists!");
            model.addAttribute("user", user);

            return "add-user";
        }

        userService.saveUser(user);

        return "redirect:/users";
    }

    @GetMapping("/users")
    public String viewUsers(Model model) {

        model.addAttribute("users", userService.getAllUsers());

        return "users";
    }

    @GetMapping("/deleteUser/{id}")
    public String deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);

        return "redirect:/users";
    }

    @GetMapping("/editUser/{id}")
    public String editUser(@PathVariable Long id, Model model) {

        User user = userService.getUserById(id);

        model.addAttribute("user", user);

        return "add-user";
    }
}