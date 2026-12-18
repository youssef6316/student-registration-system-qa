package student_reg;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end workflow tests spanning multiple frames and database state transitions.
 * Tagged [NEW-WF-01] through [NEW-WF-03], chaining Artifacts scenarios TS-01..TS-14.
 */
public class WorkflowE2ETest {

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
    void wf01_registrationToLoginToProfileViewing() {
        // [NEW-WF-01]: Registration (TS-05) -> Login (TS-01) -> Student Menu (TS-10) -> Profile Viewing (TS-11)
        register regForm = SwingTestSupport.onEdtGet(register::new);
        SwingTestSupport.setText(regForm, "userId", "2300100");
        SwingTestSupport.setText(regForm, "last_name", "Hassan");
        SwingTestSupport.setText(regForm, "first_name", "Omar");
        SwingTestSupport.setText(regForm, "middle_name", "Ali");
        SwingTestSupport.setSelected(regForm, "male", true);
        SwingTestSupport.setText(regForm, "personal_email", "omar.hassan@gmail.com");
        SwingTestSupport.setText(regForm, "contact_number", "01012345678");
        SwingTestSupport.selectItem(regForm, "year", "Year 1");
        SwingTestSupport.selectItem(regForm, "semester", "1st Semester");
        SwingTestSupport.setText(regForm, "plm_email", "omar.hassan@plm.edu.ph");
        SwingTestSupport.setText(regForm, "input_password", "Test@1234");
        SwingTestSupport.setText(regForm, "confirm_password", "Test@1234");

        SwingTestSupport.click(regForm, "confirm");
        assertTrue(SwingTestSupport.getCapturedDialogs().contains("You have successfully registered. You may now login"));

        SwingTestSupport.click(regForm, "cancel");
        logIn_frame loginFrame = SwingTestSupport.findOpenFrame(logIn_frame.class);
        assertNotNull(loginFrame, "Back from register should open logIn_frame");

        SwingTestSupport.setText(loginFrame, "user", "2300100");
        SwingTestSupport.setText(loginFrame, "password", "Test@1234");
        SwingTestSupport.click(loginFrame, "jButton1");

        student_tab menu = SwingTestSupport.findOpenFrame(student_tab.class);
        assertNotNull(menu, "Login with newly registered student should open Student Menu");
        assertEquals("2300100", SwingTestSupport.getText(menu, "id"));
        assertEquals("Not Enrolled", SwingTestSupport.getText(menu, "status"));

        SwingTestSupport.click(menu, "view_my_profile");
        view_edit_info profile = SwingTestSupport.findOpenFrame(view_edit_info.class);
        assertNotNull(profile, "View My Profile should open view_edit_info");
        assertEquals("2300100", SwingTestSupport.getText(profile, "user_id"));
        assertEquals("Hassan", SwingTestSupport.getText(profile, "last_name"));
        assertEquals("Omar", SwingTestSupport.getText(profile, "first_name"));
        assertEquals("omar.hassan@gmail.com", SwingTestSupport.getText(profile, "personal_email"));
        assertEquals("Not Enrolled", SwingTestSupport.getText(profile, "status"));
        assertEquals(0, SwingTestSupport.getTableRowCount(profile, "subject_table"));
    }

    @Test
    void wf02_loginToCourseEnrollmentToProfileVerification() {
        // [NEW-WF-02]: Login (TS-01) -> Student Menu (TS-10) -> Enrollment (TS-13, TS-14) -> Profile (TS-11)
        logIn_frame loginFrame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(loginFrame, "user", "2300001");
        SwingTestSupport.setText(loginFrame, "password", "Pass@123");
        SwingTestSupport.click(loginFrame, "jButton1");

        student_tab menu = SwingTestSupport.findOpenFrame(student_tab.class);
        assertNotNull(menu);
        assertEquals("Not Enrolled", SwingTestSupport.getText(menu, "status"));

        SwingTestSupport.click(menu, "jButton2");
        enroll enrollFrame = SwingTestSupport.findOpenFrame(enroll.class);
        assertNotNull(enrollFrame, "Enroll button should open enroll frame");
        assertEquals("Year 1", SwingTestSupport.getText(enrollFrame, "enroll_year"));
        assertEquals("2nd Semester", SwingTestSupport.getText(enrollFrame, "enroll_sem"));

        SwingTestSupport.click(enrollFrame, "enroll");
        assertTrue(SwingTestSupport.getCapturedDialogs().contains("You have successfully enrolled"));

        student_tab updatedMenu = SwingTestSupport.findOpenFrame(student_tab.class);
        assertNotNull(updatedMenu);
        assertEquals("Enrolled", SwingTestSupport.getText(updatedMenu, "status"));

        SwingTestSupport.click(updatedMenu, "view_my_profile");
        view_edit_info profile = SwingTestSupport.findOpenFrame(view_edit_info.class);
        assertNotNull(profile);
        assertEquals("Enrolled", SwingTestSupport.getText(profile, "status"));
        assertEquals("Year 1", SwingTestSupport.getText(profile, "enroll_year"));
        assertEquals("2nd Semester", SwingTestSupport.getText(profile, "enroll_sem"));
        assertEquals(2, SwingTestSupport.getTableRowCount(profile, "subject_table"));
    }

    @Test
    void wf03_loginFailureAndResetRecovery() {
        // [NEW-WF-03]: Login Failure (TS-02) -> Reset (TS-04) -> Valid Login Recovery (TS-01)
        logIn_frame loginFrame = SwingTestSupport.onEdtGet(logIn_frame::new);
        SwingTestSupport.setText(loginFrame, "user", "2300001");
        SwingTestSupport.setText(loginFrame, "password", "Wrong@999");
        SwingTestSupport.click(loginFrame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Unsuccessful login. Please recheck input."));
        assertEquals("", SwingTestSupport.getText(loginFrame, "user"));
        assertEquals("", SwingTestSupport.getText(loginFrame, "password"));

        SwingTestSupport.setText(loginFrame, "user", "typo");
        SwingTestSupport.setText(loginFrame, "password", "typo");
        SwingTestSupport.click(loginFrame, "jButton2");
        assertEquals("", SwingTestSupport.getText(loginFrame, "user"));
        assertEquals("", SwingTestSupport.getText(loginFrame, "password"));

        SwingTestSupport.clearCapturedDialogs();
        SwingTestSupport.setText(loginFrame, "user", "2300001");
        SwingTestSupport.setText(loginFrame, "password", "Pass@123");
        SwingTestSupport.click(loginFrame, "jButton1");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("Successful login. Welcome 2300001"));
        student_tab menu = SwingTestSupport.findOpenFrame(student_tab.class);
        assertNotNull(menu, "Student Menu should open after recovery login");
        assertEquals("2300001", SwingTestSupport.getText(menu, "id"));
    }
}
