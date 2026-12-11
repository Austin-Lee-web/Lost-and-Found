package com.sti.lostfound.config;

import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.User;
import com.sti.lostfound.repository.UserRepository;
import com.sti.lostfound.service.ActivityLogService;
import com.sti.lostfound.service.ItemService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * WHAT THIS FILE DOES:
 * Adds a few extra sample LOST and FOUND items for the demo. It runs once, after DataInitializer.
 * It uses the ItemService.report() method, so the new items also go into the in-memory
 * ArrayList and HashMap, just like items reported from the website.
 *
 * It only runs one time: after the first run, it writes a line to the History log, and it skips
 * the seeding when it finds that line. If you delete the History line, the samples are added again.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)   // run after DataInitializer has loaded the users
public class SampleItemSeeder implements CommandLineRunner {

    // The History line that marks this seeding as done. Searched with the History keyword search.
    private static final String MARKER = "Demo sample items added";

    private final ItemService itemService;
    private final UserRepository userRepository;
    private final ActivityLogService activityLog;

    /** Constructor injection: Spring provides the three objects. */
    public SampleItemSeeder(ItemService itemService, UserRepository userRepository,
                            ActivityLogService activityLog) {
        this.itemService = itemService;
        this.userRepository = userRepository;
        this.activityLog = activityLog;
    }

    /** Spring calls this once after startup. */
    @Override
    public void run(String... args) {
        if (!activityLog.search(MARKER, null, null).isEmpty()) {
            return;                                   // already added before
        }
        User juan = userRepository.findByEmail("student@sti.edu").orElse(null);
        User ana = userRepository.findByEmail("student2@sti.edu").orElse(null);
        User mark = userRepository.findByEmail("student3@sti.edu").orElse(null);
        if (juan == null || ana == null || mark == null) {
            return;                                   // the demo accounts are missing, so do nothing
        }

        LocalDate today = LocalDate.now();

        // LOST items: the owner's own report, no secret mark needed.
        itemService.report(ItemStatus.LOST, "Black Wallet", ItemCategory.ACCESSORIES,
                "Black leather wallet with a student ID slot.", "Library", today.minusDays(1),
                "Juan - 0917 000 0001", null, null, null, null, juan);
        itemService.report(ItemStatus.LOST, "Green Water Bottle", ItemCategory.OTHER,
                "Green stainless water bottle with a dent on the lid.", "Canteen", today.minusDays(2),
                "Mark - 0917 000 0003", null, null, null, null, mark);

        // FOUND items: the finder must give a secret mark and a custody location.
        itemService.report(ItemStatus.FOUND, "Black Earphones", ItemCategory.ELECTRONICS,
                "Black wired earphones in a small pouch.", "Gate 2", today.minusDays(1),
                "Ana - 0917 000 0002", null, "Guard office", null, "blue sticker", ana);
        itemService.report(ItemStatus.FOUND, "Water Bottle", ItemCategory.OTHER,
                "Blue plastic water bottle with a name sticker.", "Gymnasium", today,
                "Juan - 0917 000 0001", null, "Sports office", null, "dent sa ilalim", juan);
        itemService.report(ItemStatus.FOUND, "Blue Folder", ItemCategory.DOCUMENT,
                "Blue plastic folder with printed notes.", "Library", today.minusDays(2),
                "Mark - 0917 000 0003", null, "Library help desk", null, "sticker sa likod", mark);

        activityLog.log(ActivityType.ITEM_REPORTED, MARKER + " (5 items).", null);
    }
}
