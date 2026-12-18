package student_reg;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Automated functional tests for Enrollment module ({@link enroll}).
 * Mapped to Artifacts: TC-26, TC-30, TC-31 (FR-16, FR-17, FR-18, FR-19).
 */
public class EnrollmentTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.resetAndSeed();
        SwingTestSupport.installDialogInterceptor();
    }

    @AfterEach
    void tearDown() {
        SwingTestSupport.disposeAllWindows();
    }

    private enroll openEnrollFor(String studentId) {
        return SwingTestSupport.onEdtGet(() -> {
            new student_tab(studentId);
            return new enroll(studentId);
        });
    }

    @Test
    void tc26_nextPeriodYear1Sem1ToYear1Sem2() {
        // Maps to TC-26 / TC-WB-17 / TC-DF-15 | FR-16, FR-17, FR-18
        enroll enrollFrame = openEnrollFor("2300001");

        assertEquals("Year 1", SwingTestSupport.getText(enrollFrame, "current_year"));
        assertEquals("1st Semester", SwingTestSupport.getText(enrollFrame, "current_sem"));
        assertEquals("Year 1", SwingTestSupport.getText(enrollFrame, "enroll_year"));
        assertEquals("2nd Semester", SwingTestSupport.getText(enrollFrame, "enroll_sem"));
        assertEquals("BELOW ARE YOUR SUBJECTS FOR Year 1 - 2nd Semester",
                SwingTestSupport.getText(enrollFrame, "table_title"));
        assertEquals(2, SwingTestSupport.getTableRowCount(enrollFrame, "subject_table"));
        assertEquals("CPE102", SwingTestSupport.getTableValueAt(enrollFrame, "subject_table", 0, 0));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-006", description = "ENROLL is not blocked for Graduated / N/A students")
    void tc30_graduatedStudentEnrollmentBlocked() throws Exception {
        // Maps to TC-30 / TC-WB-15 / TC-DF-13 | FR-17, FR-19
        enroll enrollFrame = openEnrollFor("2300005");

        assertEquals("Graduated", SwingTestSupport.getText(enrollFrame, "enroll_year"));
        assertEquals("N/A", SwingTestSupport.getText(enrollFrame, "enroll_sem"));
        assertEquals(0, SwingTestSupport.getTableRowCount(enrollFrame, "subject_table"));

        SwingTestSupport.click(enrollFrame, "enroll");

        assertFalse(SwingTestSupport.getCapturedDialogs().contains("You have successfully enrolled"),
                "Graduated student must not be allowed to enroll");
        assertEquals(0, TestDatabaseSupport.getStudentInt("2300005", "enrolling_status"),
                "Graduated student enrolling_status must remain 0");
    }

    @Test
    void tc31_enrollCommitUpdatesDatabaseAndStatus() throws Exception {
        // Maps to TC-31 / TC-WB-20 / TC-DF-18 | FR-19
        enroll enrollFrame = openEnrollFor("2300001");

        SwingTestSupport.click(enrollFrame, "enroll");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("You have successfully enrolled"));
        assertEquals(1, TestDatabaseSupport.getStudentInt("2300001", "enrolling_status"));
        assertEquals("Year 1", TestDatabaseSupport.getStudentString("2300001", "enroll_year"));
        assertEquals("2nd Semester", TestDatabaseSupport.getStudentString("2300001", "enroll_sem"));

        student_tab menu = SwingTestSupport.findOpenFrame(student_tab.class);
        assertNotNull(menu, "Student Menu should reopen after enrollment");
        assertEquals("Enrolled", SwingTestSupport.getText(menu, "status"));
    }
}
