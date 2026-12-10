package com.sti.lostfound.config;

import com.sti.lostfound.datastructure.DataStructureManager;
import com.sti.lostfound.model.Admin;
import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.ClaimStatus;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.Student;
import com.sti.lostfound.repository.ClaimRepository;
import com.sti.lostfound.repository.ItemRepository;
import com.sti.lostfound.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * WHAT THIS FILE DOES:
 * Runs once when the app starts. If the user table is empty, it seeds the sample data (1 admin,
 * 3 students, 6 items, 2 claims). Then it loads the in-memory ArrayList, HashMap, Queue, and Stack
 * from the database. The Stack starts empty because no admin action has happened yet.
 *
 * DITO PUMAPASOK: OOP - inheritance (Admin and Student are both saved as User objects) and
 * encapsulation (passwords are hashed with PasswordEncoder before saving). DSA - loadAll() fills the
 * ArrayList (all items), the HashMap (items by id), and the Queue (pending claims, oldest first).
 */

/**
 * Runs once when the app starts.
 * 1) If the database is empty, it loads the sample data (1 admin, 3 students, 6 items, 2 claims).
 * 2) It then fills the ArrayList, HashMap, Queue, and Stack from the database.
 * On later starts the sample data is not added again.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final PasswordEncoder passwordEncoder;
    private final DataStructureManager data;

    /** Constructor injection: Spring provides every dependency. */
    public DataInitializer(UserRepository userRepository, ItemRepository itemRepository,
                           ClaimRepository claimRepository, PasswordEncoder passwordEncoder,
                           DataStructureManager data) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.passwordEncoder = passwordEncoder;
        this.data = data;
    }

    /** Spring calls this once after startup. */
    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedSampleData();
        }
        // DSA: load the in-memory structures from the database.
        data.loadAll(itemRepository.findAll(),
                claimRepository.findByStatusOrderBySubmittedAtAsc(ClaimStatus.PENDING));
    }

    /**
     * Creates the sample accounts, items, and claims.
     * Demo accounts: admin@sti.edu / Admin123!   student@sti.edu / Student123!
     * The other two students use the same password as the first student.
     */
    private void seedSampleData() {
        // OOP: Inheritance - Admin and Student are both Users.
               userRepository.save(new Admin("Maria Santos", "admin@sti.edu",
                passwordEncoder.encode("Admin123!")));
                
        Student juan = userRepository.save(new Student("Juan Dela Cruz", "student@sti.edu",
                passwordEncoder.encode("Student123!"), "2024-00101"));
        Student ana = userRepository.save(new Student("Ana Reyes", "student2@sti.edu",
                passwordEncoder.encode("Student123!"), "2024-00102"));
        Student mark = userRepository.save(new Student("Mark Villanueva", "student3@sti.edu",
                passwordEncoder.encode("Student123!"), "2024-00103"));

        LocalDate today = LocalDate.now();

        // Six items, mixed LOST and FOUND
        itemRepository.save(new Item("Black Backpack", ItemCategory.BAG, ItemStatus.LOST,
                "Black backpack with a red keychain.", "Library", today.minusDays(1),
                "Juan - 0917 000 0001", juan));
        itemRepository.save(new Item("Student ID Card", ItemCategory.ID_CARD, ItemStatus.FOUND,
                "STI student ID card with a name tag.", "Admin Office", today.minusDays(2),
                "Admin Office front desk", ana));
        Item umbrella = itemRepository.save(new Item("Blue Umbrella", ItemCategory.ACCESSORIES, ItemStatus.FOUND,
                "Blue folding umbrella with a yellow handle.", "Canteen", today.minusDays(3),
                "Canteen counter", mark));
        itemRepository.save(new Item("Scientific Calculator", ItemCategory.ELECTRONICS, ItemStatus.LOST,
                "Black calculator with CASIO printed on the front.", "Room 301", today.minusDays(4),
                "Ana - 0917 000 0002", ana));
        Item hoodie = itemRepository.save(new Item("Gray Hoodie", ItemCategory.CLOTHING, ItemStatus.FOUND,
                "Gray hoodie, size M, with a small tear on the sleeve.", "Gymnasium", today.minusDays(5),
                "Gym staff room", juan));
        itemRepository.save(new Item("Accounting Notebook", ItemCategory.DOCUMENT, ItemStatus.FOUND,
                "Spiral notebook with a blue cover.", "Library", today.minusDays(1),
                "Library help desk", mark));

        // Two sample claims, both PENDING, on FOUND items reported by someone else
        claimRepository.save(new Claim(umbrella, juan,
                "I bought this umbrella last week and I have the receipt.",
                "Store receipt and a photo of the umbrella"));
        claimRepository.save(new Claim(hoodie, ana,
                "It is my hoodie. I left it in the gym on Monday.",
                "School ID with the same gym locker number"));
    }
}
