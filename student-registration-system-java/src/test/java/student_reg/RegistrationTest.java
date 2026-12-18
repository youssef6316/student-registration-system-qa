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
 * Automated functional tests for Registration module ({@link register}).
 * Mapped to Artifacts: TC-08, TC-09, TC-12, TC-16, TC-18 (FR-06, FR-07, FR-08, FR-09, FR-10).
 */
public class RegistrationTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.resetAndSeed();
        SwingTestSupport.installDialogInterceptor();
    }

    @AfterEach
    void tearDown() {
        SwingTestSupport.disposeAllWindows();
    }

    private void populateValidR1(register form, String id) {
        SwingTestSupport.setText(form, "userId", id);
        SwingTestSupport.setText(form, "last_name", "Hassan");
        SwingTestSupport.setText(form, "first_name", "Omar");
        SwingTestSupport.setText(form, "middle_name", "Ali");
        SwingTestSupport.setSelected(form, "male", true);
        SwingTestSupport.setText(form, "personal_email", "omar.hassan@gmail.com");
        SwingTestSupport.setText(form, "contact_number", "01012345678");
        SwingTestSupport.selectItem(form, "year", "Year 1");
        SwingTestSupport.selectItem(form, "semester", "1st Semester");
        SwingTestSupport.setText(form, "plm_email", "omar.hassan@plm.edu.ph");
        SwingTestSupport.setText(form, "input_password", "Test@1234");
        SwingTestSupport.setText(form, "confirm_password", "Test@1234");
    }

    @Test
    void tc08_validRegistrationInsertsRowAndClearsForm() throws Exception {
        // Maps to TC-08 / TC-WB-07 / TC-DF-07 | FR-06, FR-08, FR-09
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValidR1(form, "2300100");

        SwingTestSupport.click(form, "confirm");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("You have successfully registered. You may now login"));
        assertTrue(TestDatabaseSupport.studentExists("2300100"));
        assertEquals(1, TestDatabaseSupport.getStudentInt("2300100", "access_type"));
        assertEquals("BSCpE", TestDatabaseSupport.getStudentString("2300100", "course"));
        assertEquals("CET", TestDatabaseSupport.getStudentString("2300100", "dept"));
        assertEquals(0, TestDatabaseSupport.getStudentInt("2300100", "enrolling_status"));
        assertNull(TestDatabaseSupport.getStudentString("2300100", "enroll_year"));
        assertNull(TestDatabaseSupport.getStudentString("2300100", "enroll_sem"));
        assertNotNull(TestDatabaseSupport.getStudentString("2300100", "last_edit"));

        assertEquals("", SwingTestSupport.getText(form, "userId"));
        assertEquals("", SwingTestSupport.getText(form, "last_name"));
        assertEquals("", SwingTestSupport.getText(form, "first_name"));
        assertEquals("", SwingTestSupport.getText(form, "input_password"));
        assertEquals("", SwingTestSupport.getText(form, "confirm_password"));
    }

    @Test
    void tc09_mismatchedPasswordsRejected() throws Exception {
        // Maps to TC-09 / TC-WB-06 / TC-DF-06 | FR-07
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValidR1(form, "2300100");
        SwingTestSupport.setText(form, "confirm_password", "Test@1235");

        SwingTestSupport.click(form, "confirm");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Password and Confirm password is not the same."));
        assertFalse(TestDatabaseSupport.studentExists("2300100"), "No row should be inserted on password mismatch");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-007", description = "Duplicate primary key shows generic 'Error' dialog instead of clear message")
    void tc12_duplicateUserIdShowsClearMessage() throws Exception {
        // Maps to TC-12 / TC-WB-11 / TC-DF-10 | FR-08
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValidR1(form, "2300001");

        SwingTestSupport.click(form, "confirm");

        assertEquals(1, TestDatabaseSupport.countStudentsById("2300001"));
        assertTrue(SwingTestSupport.getCapturedDialogs().contains("User ID already exists"),
                "Expected clear duplicate ID message, not raw 'Error' dialog");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-007", description = "Unselected sex radio silently defaults to 'Female' and inserts row")
    void tc16_unselectedSexRejected() throws Exception {
        // Maps to TC-16 / TC-WB-10 / TC-DF-09 | FR-06
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValidR1(form, "2300102");
        SwingTestSupport.setSelected(form, "male", false);
        SwingTestSupport.setSelected(form, "female", false);

        SwingTestSupport.click(form, "confirm");

        assertFalse(TestDatabaseSupport.studentExists("2300102"),
                "Registration without selecting sex must be rejected");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-010", description = "Reset leaves userId, confirm_password, sex, year, and semester populated")
    void tc18_resetClearsAllRegistrationControls() {
        // Maps to TC-18 / TC-WB-12 | FR-10
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValidR1(form, "2300103");

        SwingTestSupport.click(form, "reset");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Successful reset of input"));
        assertEquals("", SwingTestSupport.getText(form, "last_name"));
        assertEquals("", SwingTestSupport.getText(form, "input_password"));
        assertEquals("", SwingTestSupport.getText(form, "userId"), "Reset must clear userId");
        assertEquals("", SwingTestSupport.getText(form, "confirm_password"), "Reset must clear confirm_password");
        assertFalse(SwingTestSupport.isSelected(form, "male"), "Reset must clear male radio button");
        assertFalse(SwingTestSupport.isSelected(form, "female"), "Reset must clear female radio button");
    }
}
