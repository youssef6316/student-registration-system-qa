package student_reg;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AI-generated JUnit 5 tests for Login, Student Menu navigation/logout,
 * Faculty Menu reachability/behavior, and session isolation.
 */
public class AiLoginAndNavigationTest {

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
    void aiTc01_emptyCredentialsRejectedAndFieldsCleared() {
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "");
        SwingTestSupport.setText(frame, "password", "");

        SwingTestSupport.click(frame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Please recheck input."));
        assertEquals("", SwingTestSupport.getText(frame, "user"));
        assertEquals("", SwingTestSupport.getText(frame, "password"));
        assertNull(SwingTestSupport.findOpenFrame(student_tab.class));
    }

    @Test
    void aiTc02_leadingAndTrailingWhitespaceIdRejected() {
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", " 2300001 ");
        SwingTestSupport.setText(frame, "password", "Pass@123");

        SwingTestSupport.click(frame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Please recheck input."));
        assertNull(SwingTestSupport.findOpenFrame(student_tab.class));
    }

    @Test
    void aiTc03_lowercasePasswordRejectedInCaseSensitiveCollation() {
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "2300001");
        SwingTestSupport.setText(frame, "password", "pass@123");

        SwingTestSupport.click(frame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Please recheck input."),
                "Lowercase password must be rejected per FR-01");
        assertNull(SwingTestSupport.findOpenFrame(student_tab.class));
    }

    @Test
    void aiTc04_loginResetClearsTypedValuesWithoutDialog() {
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "2300001");
        SwingTestSupport.setText(frame, "password", "Pass@123");

        SwingTestSupport.click(frame, "jButton2");

        assertEquals("", SwingTestSupport.getText(frame, "user"));
        assertEquals("", SwingTestSupport.getText(frame, "password"));
        assertTrue(SwingTestSupport.getCapturedDialogs().isEmpty());
    }

    @Test
    void aiTc05_registerLinkOpensRegistrationAndDisposesLogin() {
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);

        SwingTestSupport.click(frame, "register");

        register regFrame = SwingTestSupport.findOpenFrame(register.class);
        assertNotNull(regFrame, "Clicking register link should open register form");
        assertFalse(frame.isDisplayable(), "Login frame should be disposed on navigation");
        assertEquals("UNOFFICIAL Registration System PLM.", SwingTestSupport.getText(regFrame, "jLabel4"));
        assertTrue(SwingTestSupport.getText(regFrame, "date").matches("\\d{2}-\\d{2}-\\d{4}"));
    }

    @Test
    void aiTc06_loginSqlExceptionDisplaysDatabaseErrorAndClearsInputs() throws Exception {
        try (Connection con = TestDatabaseSupport.getConnection(); Statement st = con.createStatement()) {
            st.execute("DROP TABLE student_registration");
        }
        logIn_frame frame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(frame, "user", "2300001");
        SwingTestSupport.setText(frame, "password", "Pass@123");

        SwingTestSupport.click(frame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Error accessing records"));
        assertEquals("", SwingTestSupport.getText(frame, "user"));
        assertEquals("", SwingTestSupport.getText(frame, "password"));
    }

    @Test
    void aiTc07_studentMenuPreviewBannerDateAndLogoutToLogin() {
        student_tab menu = SwingTestSupport.onEdtGet(() -> new student_tab("2300006"));

        assertEquals("2300006", SwingTestSupport.getText(menu, "id"));
        assertEquals("Diaz", SwingTestSupport.getText(menu, "last_name"));
        assertEquals("Sofia", SwingTestSupport.getText(menu, "first_name"));
        assertEquals("Ramos", SwingTestSupport.getText(menu, "middle_name"));
        assertEquals("Enrolled", SwingTestSupport.getText(menu, "status"));
        assertEquals("CET", SwingTestSupport.getText(menu, "dept"));
        assertEquals("11-25-2026", SwingTestSupport.getText(menu, "last_edit"));
        assertEquals("UNOFFICIAL Registration System PLM.", SwingTestSupport.getText(menu, "jLabel4"));
        assertTrue(SwingTestSupport.getText(menu, "date").matches("\\d{2}-\\d{2}-\\d{4}"));

        SwingTestSupport.click(menu, "jButton5");

        logIn_frame login = SwingTestSupport.findOpenFrame(logIn_frame.class);
        assertNotNull(login, "Logout should reopen logIn_frame");
        assertFalse(menu.isDisplayable(), "Student menu should be disposed on logout");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "AI-DEF-04", description = "Logout fails to clear static student_tab.loggedIn session label")
    void aiTc08_logoutMustClearStaticSessionIdentifier() {
        student_tab menu = SwingTestSupport.onEdtGet(() -> new student_tab("2300001"));
        assertEquals("2300001", SwingTestSupport.getText(menu, "loggedIn"));

        SwingTestSupport.click(menu, "jButton5");

        assertNotEquals("2300001", SwingTestSupport.getText(menu, "loggedIn"),
                "Static loggedIn must be cleared after logout so stale identity cannot leak");
    }

    @Test
    void aiTc09_studentTabMissingRecordShowsNoRecordFoundDialog() {
        student_tab menu = SwingTestSupport.onEdtGet(() -> new student_tab("9999999"));

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("No record found!"));
        assertEquals("-", SwingTestSupport.getText(menu, "id"));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-011", description = "Student Menu leaves status as '-' when enrolling_status is 2")
    void aiTc10_studentTabStatus2DisplaysPendingNotDash() {
        student_tab menu = SwingTestSupport.onEdtGet(() -> new student_tab("2300008"));

        assertEquals("Pending", SwingTestSupport.getText(menu, "status"),
                "Status code 2 should map to 'Pending' instead of remaining '-'");
    }

    @Test
    void aiTc11_facultyTabDirectInstantiationPreviewStubsAndLogout() {
        faculty_tab faculty = SwingTestSupport.onEdtGet(() -> new faculty_tab("2300007"));

        assertEquals("2300007", SwingTestSupport.getText(faculty, "id"));
        assertEquals("Bautista", SwingTestSupport.getText(faculty, "last_name"));
        assertEquals("Elena", SwingTestSupport.getText(faculty, "first_name"));
        assertEquals("Vega", SwingTestSupport.getText(faculty, "middle_name"));
        assertEquals("CET", SwingTestSupport.getText(faculty, "dept"));
        assertEquals("11-25-2026", SwingTestSupport.getText(faculty, "last_edit"));
        assertTrue(SwingTestSupport.getText(faculty, "date").matches("\\d{2}-\\d{2}-\\d{4}"));

        // Exercise placeholder stub buttons to verify stability
        SwingTestSupport.click(faculty, "jButton2");
        SwingTestSupport.click(faculty, "jButton3");
        SwingTestSupport.click(faculty, "jButton4");
        assertTrue(SwingTestSupport.getCapturedDialogs().isEmpty());

        SwingTestSupport.click(faculty, "jButton5");
        assertNotNull(SwingTestSupport.findOpenFrame(logIn_frame.class), "Faculty logout should return to login");
        assertFalse(faculty.isDisplayable());
    }

    @Test
    void aiTc12_facultyTabMissingRecordShowsNoRecordFoundDialog() {
        faculty_tab faculty = SwingTestSupport.onEdtGet(() -> new faculty_tab("9999999"));

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("No record found!"));
        assertEquals("-", SwingTestSupport.getText(faculty, "id"));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-009", description = "view_edit_info.returnToPrevious() lacks case 2 and traps faculty with error dialog")
    void aiTc13_facultyProfileDoneShouldReturnToFacultyMenu() {
        faculty_tab faculty = SwingTestSupport.onEdtGet(() -> new faculty_tab("2300007"));
        SwingTestSupport.click(faculty, "view_my_profile");

        view_edit_info profile = SwingTestSupport.findOpenFrame(view_edit_info.class);
        assertNotNull(profile);
        assertFalse(faculty.isDisplayable());

        SwingTestSupport.click(profile, "done");

        assertFalse(SwingTestSupport.getCapturedDialogs().contains("Error in accessing database"),
                "Faculty returning from profile should not trigger database access error");
        assertNotNull(SwingTestSupport.findOpenFrame(faculty_tab.class),
                "DONE from faculty profile should return to faculty_tab");
    }
}
