
package BugTrackingSystem.BugTracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import BugTrackingSystem.BugTracker.entity.User;
import BugTrackingSystem.BugTracker.enumtype.Role;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    List<User> findByRole(Role role);
}
