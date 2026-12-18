package student_reg;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AI-generated JUnit 5 tests covering full next-period progression matrix,
 * Summer-year logic defect, NULL-safety, asymmetric session identity, and fault injection.
 */
public class AiEnrollmentProgressionAndFaultTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.resetAndSeed();
        SwingTestSupport.installDialogInterceptor();
    }

    @AfterEach
    void tearDown() throws Exception {
        SwingTestSupport.disposeAllWindows();
        TestDatabaseSupport.resetAndSeed();
    }

    private enroll openEnrollFor(String studentId) {
        return SwingTestSupport.onEdtGet(() -> {
            new student_tab(studentId);
            return new enroll(studentId);
        });
    }

    private void updateStudentPeriod(String id, String year, String sem, int status) throws Exception {
        try (Connection con = TestDatabaseSupport.getConnection();
             PreparedStatement pst = con.prepareStatement(
                     "UPDATE student_registration SET current_year=?, current_sem=?, enrolling_status=? WHERE id=?")) {
            pst.setString(1, year);
            pst.setString(2, sem);
            pst.setInt(3, status);
            pst.setString(4, id);
            pst.executeUpdate();
        }
    }

    @ParameterizedTest
    @CsvSource({
            "2300006, 'Year 1', '2nd Semester', 'Year 2', '1st Semester', 'CPE201'",
            "2300007, 'Year 2', '1st Semester', 'Year 2', '2nd Semester', 'CPE202'",
            "2300002, 'Year 2', '2nd Semester', 'Year 3', '1st Semester', 'CPE301'",
            "2300003, 'Year 3', '2nd Semester', 'Year 3', 'Summer (For Year 3 only)', 'CPE303'",
            "2300004, 'Year 3', 'Summer (For Year 3 only)', 'Year 4', '1st Semester', 'CPE401'"
    })
    void aiTc25_allIntermediatePeriodTransitionsAndSyllabus(
            String studentId, String curYear, String curSem,
            String expYear, String expSem, String expSubjectCode) {
        enroll frame = openEnrollFor(studentId);

        assertEquals(curYear, SwingTestSupport.getText(frame, "current_year"));
        assertEquals(curSem, SwingTestSupport.getText(frame, "current_sem"));
        assertEquals(expYear, SwingTestSupport.getText(frame, "enroll_year"));
        assertEquals(expSem, SwingTestSupport.getText(frame, "enroll_sem"));
        assertEquals("BELOW ARE YOUR SUBJECTS FOR " + expYear + " - " + expSem,
                SwingTestSupport.getText(frame, "table_title"));
        assertTrue(SwingTestSupport.getTableRowCount(frame, "subject_table") >= 1);
        assertEquals(expSubjectCode, SwingTestSupport.getTableValueAt(frame, "subject_table", 0, 0));
    }

    @Test
    void aiTc26_year3AndYear4FirstSemesterTransitions() throws Exception {
        updateStudentPeriod("2300001", "Year 3", "1st Semester", 0);
        enroll y3s1 = openEnrollFor("2300001");
        assertEquals("Year 3", SwingTestSupport.getText(y3s1, "enroll_year"));
        assertEquals("2nd Semester", SwingTestSupport.getText(y3s1, "enroll_sem"));
        assertEquals("CPE302", SwingTestSupport.getTableValueAt(y3s1, "subject_table", 0, 0));

        SwingTestSupport.disposeAllWindows();
        updateStudentPeriod("2300001", "Year 4", "1st Semester", 0);
        enroll y4s1 = openEnrollFor("2300001");
        assertEquals("Year 4", SwingTestSupport.getText(y4s1, "enroll_year"));
        assertEquals("2nd Semester", SwingTestSupport.getText(y4s1, "enroll_sem"));
        assertEquals("CPE402", SwingTestSupport.getTableValueAt(y4s1, "subject_table", 0, 0));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "AI-DEF-01", description = "Summer check ignores current_year, jumping Year 1 Summer directly to Year 4 1st Sem")
    void aiTc27_year1WithSummerMustNotSkipToYear4() throws Exception {
        updateStudentPeriod("2300001", "Year 1", "Summer (For Year 3 only)", 0);

        enroll frame = openEnrollFor("2300001");

        assertNotEquals("Year 4", SwingTestSupport.getText(frame, "enroll_year"),
                "Year 1 Summer student must not skip Years 2 and 3 into Year 4");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "AI-DEF-02", description = "NULL current_sem triggers swallowed NPE in enroll.showPreviewInfo()")
    void aiTc28_nullCurrentSemesterHandledWithoutSwallowedNpe() throws Exception {
        updateStudentPeriod("2300001", "Year 1", null, 0);

        enroll frame = openEnrollFor("2300001");

        assertNotEquals("-", SwingTestSupport.getText(frame, "enroll_year"),
                "NULL current_sem should not silently abort showPreviewInfo leaving '-'");
    }

    @Test
    void aiTc29_orphanStudentInEnrollShowsNoRecordFoundDialog() {
        enroll frame = openEnrollFor("9999999");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("No record found!"));
        assertEquals("-", SwingTestSupport.getText(frame, "enroll_year"));
        assertEquals("-", SwingTestSupport.getText(frame, "enroll_sem"));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-006", description = "Already-enrolled student (status=1) is allowed to re-enroll and overwrite")
    void aiTc30_alreadyEnrolledStudentBlockedFromReEnrolling() throws Exception {
        enroll frame = openEnrollFor("2300006");

        SwingTestSupport.click(frame, "enroll");

        assertFalse(SwingTestSupport.getCapturedDialogs().contains("You have successfully enrolled"),
                "Already-enrolled student (status=1) must not be allowed to re-enroll");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-005", description = "student_tab passes id label ('-') to enroll UPDATE while preview uses static loggedIn")
    void aiTc31_asymmetricSessionIdentityCausesSilentUpdateMiss() throws Exception {
        student_tab menu = SwingTestSupport.onEdtGet(() -> new student_tab("2300003"));
        // Simulate showPreviewInfo failure leaving id label as '-'
        SwingTestSupport.onEdt(() -> {
            try {
                var f = student_tab.class.getDeclaredField("id");
                f.setAccessible(true);
                ((javax.swing.JLabel) f.get(menu)).setText("-");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        SwingTestSupport.click(menu, "jButton2");
        enroll frame = SwingTestSupport.findOpenFrame(enroll.class);
        assertEquals("Year 3", SwingTestSupport.getText(frame, "current_year"));

        SwingTestSupport.click(frame, "enroll");

        assertEquals(1, TestDatabaseSupport.getStudentInt("2300003", "enrolling_status"),
                "Enrollment UPDATE must target loggedIn user 2300003 rather than id='-'");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-004", description = "ENROLL shows 'You have successfully enrolled' even when SQL UPDATE fails")
    void aiTc32_enrollDatabaseFailureMustNotShowSuccessDialog() throws Exception {
        enroll frame = openEnrollFor("2300001");
        try (Connection con = TestDatabaseSupport.getConnection(); Statement st = con.createStatement()) {
            st.execute("DROP TABLE student_registration");
        }

        SwingTestSupport.click(frame, "enroll");

        assertFalse(SwingTestSupport.getCapturedDialogs().contains("You have successfully enrolled"),
                "Success dialog must not fire when SQL UPDATE fails");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-012", description = "enroll.showTable() shows copy-paste 'Unsuccessful login' dialog on syllabus SQL error")
    void aiTc33_enrollMissingSyllabusShowsAccurateSyllabusErrorNotLoginError() throws Exception {
        try (Connection con = TestDatabaseSupport.getConnection(); Statement st = con.createStatement()) {
            st.execute("DROP TABLE bscpe_syllabus");
        }

        openEnrollFor("2300001");

        assertFalse(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Error accessing records"),
                "Syllabus SQL failure must not display 'Unsuccessful login' dialog");
    }
}
