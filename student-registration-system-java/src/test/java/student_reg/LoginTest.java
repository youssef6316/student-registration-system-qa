package student_reg;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Automated functional tests for Login module ({@link logIn_frame}).
 * Mapped to Artifacts: TC-01, TC-02, TC-03, TC-06, TC-33 (FR-01, FR-02, FR-03, FR-20).
 */
public class LoginTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.resetAndSeed();
        SwingTestSupport.installDialogInterceptor();
    }

    @AfterEach
    void tearDown() {
        SwingTestSupport.disposeAllWindows();
    }

    @Test
    void tc01_validStudentLoginOpensStudentMenu() {
        // Maps to TC-01 / TC-WB-01 / TC-DF-01 | FR-01, FR-02
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "2300001");
        SwingTestSupport.setText(frame, "password", "Pass@123");

        SwingTestSupport.click(frame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Successful login. Welcome 2300001"),
                "Expected welcome dialog for valid student U1");
        student_tab menu = SwingTestSupport.findOpenFrame(student_tab.class);
        assertNotNull(menu, "Student Menu should open for access_type=1");
        assertEquals("2300001", SwingTestSupport.getText(menu, "id"));
        assertFalse(frame.isDisplayable(), "Login frame should be disposed after successful login");
    }

    @Test
    void tc02_wrongPasswordShowsErrorAndClearsFields() {
        // Maps to TC-02 | FR-01, FR-03
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "2300001");
        SwingTestSupport.setText(frame, "password", "Wrong@999");

        SwingTestSupport.click(frame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Please recheck input."));
        assertEquals("", SwingTestSupport.getText(frame, "user"));
        assertEquals("", SwingTestSupport.getText(frame, "password"));
        assertNull(SwingTestSupport.findOpenFrame(student_tab.class), "Student Menu must not open on wrong password");
    }

    @Test
    void tc03_unregisteredIdShowsErrorAndClearsFields() {
        // Maps to TC-03 / TC-WB-03 / TC-DF-03 | FR-01, FR-03
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "9999999");
        SwingTestSupport.setText(frame, "password", "Pass@123");

        SwingTestSupport.click(frame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Please recheck input."));
        assertEquals("", SwingTestSupport.getText(frame, "user"));
        assertEquals("", SwingTestSupport.getText(frame, "password"));
        assertNull(SwingTestSupport.findOpenFrame(student_tab.class), "Student Menu must not open for unregistered ID");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-009", description = "switch(access_type) in logIn_frame has no case 2; faculty_tab is unreachable")
    void tc06_nonStudentRoleRoutesToFaculty() {
        // Maps to TC-06 / TC-WB-02 / TC-DF-02 | FR-02, FR-20
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "2300007");
        SwingTestSupport.setText(frame, "password", "Pass@123");

        SwingTestSupport.click(frame, "jButton1");

        assertFalse(SwingTestSupport.getCapturedDialogs().contains("Error in accessing database"),
                "Non-student role (access_type=2) should not trigger database access error");
        assertNotNull(SwingTestSupport.findOpenFrame(faculty_tab.class),
                "Faculty Menu should open for access_type=2");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-001", description = "Unsanitized SQL string concatenation allows authentication bypass")
    void tc33_sqlInjectionPayloadRejected() {
        // Maps to TC-33 / TC-WB-05 / TC-DF-05 | FR-01
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "' OR '1'='1' -- ");
        SwingTestSupport.setText(frame, "password", "x");

        SwingTestSupport.click(frame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Please recheck input."),
                "SQL injection payload must be rejected");
        assertNull(SwingTestSupport.findOpenFrame(student_tab.class),
                "SQL injection payload must not open Student Menu");
    }
}
