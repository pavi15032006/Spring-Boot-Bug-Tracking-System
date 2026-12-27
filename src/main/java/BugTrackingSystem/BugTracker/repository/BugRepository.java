
package BugTrackingSystem.BugTracker.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import BugTrackingSystem.BugTracker.entity.Bug;
import BugTrackingSystem.BugTracker.entity.User;
import BugTrackingSystem.BugTracker.enumtype.BugStatus;

public interface BugRepository extends JpaRepository<Bug, Long> {

    long countByStatus(BugStatus status);

    List<Bug> findByBugTitleContainingIgnoreCase(String keyword);

    List<Bug> findByStatus(BugStatus status);

    // Get bugs assigned to a particular user
    List<Bug> findByAssignedUser(User assignedUser);
}
