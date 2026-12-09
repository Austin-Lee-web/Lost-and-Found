package com.sti.lostandfound.repository;

import com.sti.lostandfound.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Database access for users (students and admins).
 * Spring Data writes the SQL for the derived method names automatically.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Finds a user by email, ignoring upper and lower case. Used at login. */
    Optional<User> findByEmailIgnoreCase(String email);

    /** True if an account with this email already exists. */
    boolean existsByEmailIgnoreCase(String email);

    /** True if a student number is already used. Written as a query because studentNumber exists only on Student. */
    @Query("SELECT COUNT(s) > 0 FROM Student s WHERE s.studentNumber = :studentNumber")
    boolean studentNumberExists(@Param("studentNumber") String studentNumber);

    @Query("SELECT COUNT(u) FROM User u WHERE TYPE(u) = Student")
    long countStudents();

    @Query("SELECT COUNT(u) FROM User u WHERE TYPE(u) = Admin")
    long countAdmins();
}
