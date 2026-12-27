
package BugTrackingSystem.BugTracker.serviceimpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import BugTrackingSystem.BugTracker.entity.Bug;
import BugTrackingSystem.BugTracker.entity.User;
import BugTrackingSystem.BugTracker.enumtype.BugStatus;
import BugTrackingSystem.BugTracker.repository.BugRepository;
import BugTrackingSystem.BugTracker.service.BugService;

@Service
public class BugServiceImpl implements BugService {

    @Autowired
    private BugRepository bugRepository;

    @Override
    public Bug saveBug(Bug bug) {
        return bugRepository.save(bug);
    }

    @Override
    public List<Bug> getAllBugs() {
        return bugRepository.findAll();
    }

    @Override
    public Bug getBugById(Long id) {
        return bugRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteBug(Long id) {
        bugRepository.deleteById(id);
    }

    @Override
    public long countByStatus(BugStatus status) {
        return bugRepository.countByStatus(status);
    }

    @Override
    public List<Bug> searchBug(String keyword) {
        return bugRepository.findByBugTitleContainingIgnoreCase(keyword);
    }

    @Override
    public List<Bug> getBugsByStatus(BugStatus status) {
        return bugRepository.findByStatus(status);
    }

    @Override
    public List<Bug> getBugsByAssignedUser(User user) {
        return bugRepository.findByAssignedUser(user);
    }
}
