
package BugTrackingSystem.BugTracker.service;

import java.util.List;

import BugTrackingSystem.BugTracker.entity.User;
import BugTrackingSystem.BugTracker.enumtype.Role;

public interface UserService {

    User saveUser(User user);

    List<User> getAllUsers();

    User getUserById(Long id);

    void deleteUser(Long id);

    User findByEmail(String email);

    List<User> getUsersByRole(Role role);
}
