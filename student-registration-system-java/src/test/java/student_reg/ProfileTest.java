package student_reg;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Automated functional tests for Profile module ({@link view_edit_info}).
 * Mapped to Artifacts: TC-21, TC-22, TC-23 (FR-13, FR-14, FR-15).
 */
public class ProfileTest {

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
    void tc21_nonEnrolledProfileDisplaysFieldsAndEmptyTable() {
        // Maps to TC-21 / TC-WB-22 / TC-DF-20 | FR-13, FR-15
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300001"));

        assertEquals("2300001", SwingTestSupport.getText(profile, "user_id"));
        assertEquals("Santos", SwingTestSupport.getText(profile, "last_name"));
        assertEquals("Juan", SwingTestSupport.getText(profile, "first_name"));
        assertEquals("Not Enrolled", SwingTestSupport.getText(profile, "status"));
        assertEquals("BSCpE", SwingTestSupport.getText(profile, "course"));
        assertEquals(0, SwingTestSupport.getTableRowCount(profile, "subject_table"),
                "Non-enrolled student should have an empty subject table");
    }

    @Test
    void tc22_enrolledProfileDisplaysSyllabusSubjects() {
        // Maps to TC-22 / TC-WB-23 / TC-DF-20 | FR-13, FR-15
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300006"));

        assertEquals("2300006", SwingTestSupport.getText(profile, "user_id"));
        assertEquals("Enrolled", SwingTestSupport.getText(profile, "status"));
        assertEquals("Year 1", SwingTestSupport.getText(profile, "enroll_year"));
        assertEquals("2nd Semester", SwingTestSupport.getText(profile, "enroll_sem"));
        assertEquals(2, SwingTestSupport.getTableRowCount(profile, "subject_table"));
        assertEquals("CPE102", SwingTestSupport.getTableValueAt(profile, "subject_table", 0, 0));
        assertEquals("MATH102", SwingTestSupport.getTableValueAt(profile, "subject_table", 1, 0));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-002, DEF-003", description = "UPDATE targets non-existent column mobile_number and swallows SQLException")
    void tc23_editContactAndEmailPersistsToDatabase() throws Exception {
        // Maps to TC-23 / TC-WB-25 / TC-DF-22 | FR-14
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300001"));
        SwingTestSupport.setText(profile, "personal_email", "new.mail@gmail.com");
        SwingTestSupport.setText(profile, "contact_number", "01099998888");

        SwingTestSupport.click(profile, "done");

        assertEquals("new.mail@gmail.com",
                TestDatabaseSupport.getStudentString("2300001", "personal_email"),
                "Updated personal_email must persist to DB");
        assertEquals("01099998888",
                TestDatabaseSupport.getStudentString("2300001", "contact_number"),
                "Updated contact_number must persist to DB");
    }
}
