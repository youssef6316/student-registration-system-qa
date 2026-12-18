package student_reg;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import javax.swing.WindowConstants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AI-generated JUnit 5 tests for Profile (view_edit_info), password exposure,
 * returnToPrevious fault paths, second-order SQL injection, and cross-cutting invariants.
 */
public class AiProfileAndSecurityTest {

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

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-011", description = "Profile status label remains '-' for enrolling_status=2")
    void aiTc34_profileStatus2DisplaysPendingInsteadOfDash() {
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300008"));

        assertEquals("Pending", SwingTestSupport.getText(profile, "status"));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-008", description = "Profile renders plaintext user password directly in JLabel")
    void aiTc35_profileMustNotExposePlaintextPassword() {
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300001"));

        assertNotEquals("Pass@123", SwingTestSupport.getText(profile, "password"),
                "Profile UI must mask password rather than displaying plaintext");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-003", description = "Clearing email/contact and clicking DONE silently fails and navigates away")
    void aiTc36_emptyProfileContactUpdateRejectedAndStaysOnProfile() throws Exception {
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300001"));
        SwingTestSupport.setText(profile, "personal_email", "");
        SwingTestSupport.setText(profile, "contact_number", "");

        SwingTestSupport.click(profile, "done");

        assertEquals("juan@gmail.com", TestDatabaseSupport.getStudentString("2300001", "personal_email"));
        assertTrue(profile.isDisplayable(), "Profile frame must stay open when update input is empty/invalid");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-001, DEF-002", description = "Apostrophe in personal_email and mobile_number column mismatch break update")
    void aiTc37_profileEmailWithApostrophePersistsSafely() throws Exception {
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300001"));
        SwingTestSupport.setText(profile, "personal_email", "o'brien@mail.com");

        SwingTestSupport.click(profile, "done");

        assertEquals("o'brien@mail.com", TestDatabaseSupport.getStudentString("2300001", "personal_email"));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-003", description = "DB failure during showAllInfo leaves return_type=0, trapping user on DONE")
    void aiTc38_profileReturnToPreviousHandlesReturnTypeZeroGracefully() throws Exception {
        try (Connection con = TestDatabaseSupport.getConnection(); Statement st = con.createStatement()) {
            st.execute("DROP TABLE student_registration");
        }
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300001"));

        SwingTestSupport.click(profile, "done");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Error in accessing database"));
        assertFalse(profile.isDisplayable(),
                "User should not be trapped on broken Profile screen when closing via DONE");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-012", description = "view_edit_info.showTable() shows 'Unsuccessful login' copy-paste dialog on syllabus failure")
    void aiTc39_profileMissingSyllabusShowsSyllabusErrorNotLoginError() throws Exception {
        try (Connection con = TestDatabaseSupport.getConnection(); Statement st = con.createStatement()) {
            st.execute("DROP TABLE bscpe_syllabus");
        }
        SwingTestSupport.onEdtGet(() -> new view_edit_info("2300006"));

        assertFalse(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Error accessing records"),
                "Profile syllabus error must not reuse 'Unsuccessful login' dialog text");
    }

    @Test
    void aiTc40_profileMissingRecordShowsNoRecordFoundDialog() {
        view_edit_info profile = SwingTestSupport.onEdtGet(() -> new view_edit_info("9999999"));

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("No record found!"));
        assertEquals(0, SwingTestSupport.getTableRowCount(profile, "subject_table"));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "AI-DEF-03", description = "Second-order SQL injection/quote failure when stored id contains single quote")
    void aiTc41_secondOrderQuoteInStoredIdDoesNotBreakEnrollmentUpdate() throws Exception {
        String quotedId = "2300'999";
        try (Connection con = TestDatabaseSupport.getConnection();
             PreparedStatement pst = con.prepareStatement(
                     "INSERT INTO student_registration VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)")) {
            pst.setString(1, quotedId);
            pst.setString(2, "Pass@123");
            pst.setInt(3, 1);
            pst.setString(4, "Test");
            pst.setString(5, "Quote");
            pst.setString(6, "Q");
            pst.setString(7, "Male");
            pst.setString(8, "BSCpE");
            pst.setString(9, "CET");
            pst.setInt(10, 0);
            pst.setString(11, "quote@plm.edu.ph");
            pst.setString(12, "quote@gmail.com");
            pst.setString(13, "09170000000");
            pst.setString(14, "12-11-2026");
            pst.setString(15, "Year 1");
            pst.setString(16, "1st Semester");
            pst.setNull(17, java.sql.Types.VARCHAR);
            pst.setNull(18, java.sql.Types.VARCHAR);
            pst.executeUpdate();
        }

        SwingTestSupport.onEdtGet(() -> new student_tab(quotedId));
        enroll frame = SwingTestSupport.onEdtGet(() -> new enroll(quotedId));
        SwingTestSupport.click(frame, "enroll");

        assertEquals(1, TestDatabaseSupport.getStudentInt(quotedId, "enrolling_status"),
                "Enrollment UPDATE should use PreparedStatement so quotes in ID do not break SQL");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "AI-DEF-04", description = "Secondary frames use EXIT_ON_CLOSE instead of DISPOSE_ON_CLOSE")
    void aiTc42_secondaryFramesUseDisposeOnCloseInsteadOfExitOnClose() {
        register regFrame = SwingTestSupport.onEdtGet(register::new);
        student_tab stuFrame = SwingTestSupport.onEdtGet(() -> new student_tab("2300001"));
        faculty_tab facFrame = SwingTestSupport.onEdtGet(() -> new faculty_tab("2300007"));
        view_edit_info profFrame = SwingTestSupport.onEdtGet(() -> new view_edit_info("2300001"));
        enroll enrFrame = SwingTestSupport.onEdtGet(() -> new enroll("2300001"));

        assertEquals(WindowConstants.DISPOSE_ON_CLOSE, regFrame.getDefaultCloseOperation());
        assertEquals(WindowConstants.DISPOSE_ON_CLOSE, stuFrame.getDefaultCloseOperation());
        assertEquals(WindowConstants.DISPOSE_ON_CLOSE, facFrame.getDefaultCloseOperation());
        assertEquals(WindowConstants.DISPOSE_ON_CLOSE, profFrame.getDefaultCloseOperation());
        assertEquals(WindowConstants.DISPOSE_ON_CLOSE, enrFrame.getDefaultCloseOperation());
    }
}
