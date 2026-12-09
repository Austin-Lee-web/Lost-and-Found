package com.sti.lostandfound.service;

import com.sti.lostandfound.datastructure.AdminAction;
import com.sti.lostandfound.datastructure.DataStructureManager;
import com.sti.lostandfound.model.Claim;
import com.sti.lostandfound.model.ClaimStatus;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.model.Student;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Builds the numbers and lists shown on the Student and Admin dashboards.
 * Every value comes from the database or the data structures, never from fixed text.
 */
@Service
public class DashboardService {

    /** Totals for the admin dashboard cards. */
    public record AdminStats(long totalUsers, long lostItems, long foundItems, long pendingClaims,
                             long approvedClaims, long returnedItems, int claimsInQueue) {
    }

    /** Totals for the student dashboard cards. */
    public record StudentStats(long lostReports, long foundReports, long activeClaims) {
    }

    private final UserService userService;
    private final ItemService itemService;
    private final ClaimService claimService;
    private final DataStructureManager dataStructures;

    public DashboardService(UserService userService, ItemService itemService,
                            ClaimService claimService, DataStructureManager dataStructures) {
        this.userService = userService;
        this.itemService = itemService;
        this.claimService = claimService;
        this.dataStructures = dataStructures;
    }

    @Transactional(readOnly = true)
    public AdminStats adminStats() {
        return new AdminStats(
                userService.countAll(),
                itemService.countByStatus(ItemStatus.LOST),
                itemService.countByStatus(ItemStatus.FOUND),
                claimService.countByStatus(ClaimStatus.PENDING),
                claimService.countByStatus(ClaimStatus.APPROVED),
                itemService.countByStatus(ItemStatus.RETURNED),
                dataStructures.pendingClaimCount());
    }

    /**
     * Counts are based on each item's current status.
     */
    @Transactional(readOnly = true)
    public StudentStats studentStats(Student student) {
        List<Item> reports = itemService.findReportsBy(student);
        long lost = reports.stream().filter(item -> item.getStatus() == ItemStatus.LOST).count();
        long found = reports.stream().filter(item -> item.getStatus() == ItemStatus.FOUND).count();
        return new StudentStats(lost, found, claimService.countActiveForClaimant(student));
    }

    @Transactional(readOnly = true)
    public List<Item> recentItems() {
        return itemService.findRecent();
    }

    @Transactional(readOnly = true)
    public List<Claim> recentClaims() {
        return claimService.findRecent();
    }

    /** The newest administrative actions, read from the stack (last in, first out). */
    public List<AdminAction> recentAdminActions() {
        return dataStructures.recentActions(8);
    }
}
