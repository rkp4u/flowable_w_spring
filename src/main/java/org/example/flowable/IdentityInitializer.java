package org.example.flowable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.idm.api.Group;
import org.flowable.engine.IdentityService;
import org.flowable.idm.api.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds Flowable's identity tables (ACT_ID_USER, ACT_ID_GROUP, ACT_ID_MEMBERSHIP)
 * with sample users and groups on application startup.
 *
 * This populates the IDM engine so that candidateGroups in BPMN
 * can be resolved to actual users.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IdentityInitializer implements CommandLineRunner {

    private final IdentityService idmIdentityService;

    @Override
    public void run(String... args) {
        // Only seed if no users exist yet (idempotent)
        if (idmIdentityService.createUserQuery().userId("kermit").count() > 0) {
            log.info("Identity data already exists, skipping initialization");

            // Step 7: Ensure warehouse group exists (handles upgrade from Steps 1-6 DB)
            if (idmIdentityService.createGroupQuery().groupId("warehouse").count() == 0) {
                log.info("=== Adding Step 7 Identity Data (warehouse group) ===");
                createGroup("warehouse", "Warehouse");
                addMembership("kermit", "warehouse");
                addMembership("gonzo", "warehouse");
                log.info("=== Step 7 Identity Data Added ===");
            }

            return;
        }

        log.info("=== Initializing Flowable Identity Data ===");

        // Create groups
        createGroup("managers", "Managers");
        createGroup("employees", "Employees");
        createGroup("warehouse", "Warehouse");

        // Create users
        createUser("kermit", "Kermit", "The Frog", "kermit@example.com");
        createUser("fozzie", "Fozzie", "Bear", "fozzie@example.com");
        createUser("gonzo", "Gonzo", "The Great", "gonzo@example.com");

        // Assign users to groups
        // kermit & fozzie are managers — they can see and claim manager tasks
        // gonzo is only an employee — he cannot see manager tasks
        // kermit & gonzo are warehouse workers — they can prepare shipments
        addMembership("kermit", "managers");
        addMembership("kermit", "employees");
        addMembership("kermit", "warehouse");
        addMembership("fozzie", "managers");
        addMembership("fozzie", "employees");
        addMembership("gonzo", "employees");
        addMembership("gonzo", "warehouse");

        log.info("=== Identity Data Initialized ===");
        log.info("Users: kermit (manager, warehouse), fozzie (manager), gonzo (employee, warehouse)");
        log.info("Groups: managers [kermit, fozzie], employees [kermit, fozzie, gonzo], warehouse [kermit, gonzo]");
    }

    private void createGroup(String groupId, String groupName) {
        Group group = idmIdentityService.newGroup(groupId);
        group.setName(groupName);
        idmIdentityService.saveGroup(group);
        log.info("Created group: {} ({})", groupId, groupName);
    }

    private void createUser(String userId, String firstName, String lastName, String email) {
        User user = idmIdentityService.newUser(userId);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        idmIdentityService.saveUser(user);
        log.info("Created user: {} ({} {})", userId, firstName, lastName);
    }

    private void addMembership(String userId, String groupId) {
        idmIdentityService.createMembership(userId, groupId);
        log.info("  {} → {}", userId, groupId);
    }
}
