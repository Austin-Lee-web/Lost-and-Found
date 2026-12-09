package com.sti.lostandfound.config;

import com.sti.lostandfound.model.Role;
import com.sti.lostandfound.repository.UserRepository;
import com.sti.lostandfound.service.ClaimService;
import com.sti.lostandfound.service.ItemService;
import com.sti.lostandfound.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Creates the first admin account when the database is empty, so someone can log in.
 * No sample students, items, or claims are created. On later starts it rebuilds the
 * in-memory data structures (ArrayList, HashMap, Queue) from the saved records.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final UserService userService;
    private final ItemService itemService;
    private final ClaimService claimService;

    public DataInitializer(UserRepository userRepository, UserService userService,
                           ItemService itemService, ClaimService claimService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.itemService = itemService;
        this.claimService = claimService;
    }

    @Override
    public void run(String... args) {
        boolean firstRun = userRepository.count() == 0;
        if (firstRun) {
            log.info("Empty database detected. Creating the first admin account.");
            // Only the admin is created. Students are added through Admin > User Management,
            // and items and claims are added through the app itself during the demo.
            userService.createUser(Role.ADMIN, "Maria Santos", "santos@admin.sti.edu", null, "Admin123!", null);
            log.info("Admin account created. Sign in with santos@admin.sti.edu.");
        } else {
            // The data already exists, so rebuild the ArrayList, HashMap, and Queue from the database.
            itemService.reloadIndex();
            claimService.reloadQueue();
        }
    }
}