
package BugTrackingSystem.BugTracker.service;

import java.util.List;

import BugTrackingSystem.BugTracker.entity.Bug;
import BugTrackingSystem.BugTracker.entity.User;
import BugTrackingSystem.BugTracker.enumtype.BugStatus;

public interface BugService {

    Bug saveBug(Bug bug);

    List<Bug> getAllBugs();

    Bug getBugById(Long id);

    void deleteBug(Long id);

    long countByStatus(BugStatus status);

    List<Bug> searchBug(String keyword);

    List<Bug> getBugsByStatus(BugStatus status);

    // Get bugs assigned to a particular user
    List<Bug> getBugsByAssignedUser(User user);

}
