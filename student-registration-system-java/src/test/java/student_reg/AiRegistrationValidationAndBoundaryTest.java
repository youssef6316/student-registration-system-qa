package student_reg;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import javax.swing.JComboBox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AI-generated JUnit 5 tests for Registration validation, boundary values (BVA),
 * invalid data rejection, navigation, and SQL injection resistance.
 */
public class AiRegistrationValidationAndBoundaryTest {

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

    private void populateValid(register form, String id) {
        SwingTestSupport.setText(form, "userId", id);
        SwingTestSupport.setText(form, "last_name", "Nabil");
        SwingTestSupport.setText(form, "first_name", "Sara");
        SwingTestSupport.setText(form, "middle_name", "Adel");
        SwingTestSupport.setSelected(form, "female", true);
        SwingTestSupport.setText(form, "personal_email", "sara.nabil@gmail.com");
        SwingTestSupport.setText(form, "contact_number", "01098765432");
        SwingTestSupport.selectItem(form, "year", "Year 2");
        SwingTestSupport.selectItem(form, "semester", "1st Semester");
        SwingTestSupport.setText(form, "plm_email", "sara.nabil@plm.edu.ph");
        SwingTestSupport.setText(form, "input_password", "Test@1234");
        SwingTestSupport.setText(form, "confirm_password", "Test@1234");
    }

    @Test
    void aiTc14_femaleRadioRegistrationPersistsFemaleGender() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValid(form, "2300101");

        SwingTestSupport.click(form, "confirm");

        assertTrue(SwingTestSupport.getCapturedDialogs().contains("You have successfully registered. You may now login"));
        assertEquals("Female", TestDatabaseSupport.getStudentString("2300101", "sex"));
        assertEquals("Year 2", TestDatabaseSupport.getStudentString("2300101", "current_year"));
    }

    @Test
    void aiTc15_backButtonReturnsToLoginWithoutInsertingRecord() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValid(form, "2300199");

        SwingTestSupport.click(form, "cancel");

        assertNotNull(SwingTestSupport.findOpenFrame(logIn_frame.class));
        assertFalse(form.isDisplayable());
        assertFalse(TestDatabaseSupport.studentExists("2300199"));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-007", description = "Empty mandatory fields and empty passwords bypass validation and insert blank row")
    void aiTc16_emptyMandatoryFieldsAndEmptyPasswordRejected() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        SwingTestSupport.setSelected(form, "male", true);

        SwingTestSupport.click(form, "confirm");

        assertFalse(TestDatabaseSupport.studentExists(""),
                "Empty userId and empty passwords must be rejected");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "AI-DEF-03", description = "Whitespace-only inputs pass equality check and insert blank-space row")
    void aiTc17_whitespaceOnlyFieldsRejected() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        SwingTestSupport.setText(form, "userId", "   ");
        SwingTestSupport.setText(form, "last_name", "   ");
        SwingTestSupport.setText(form, "first_name", "   ");
        SwingTestSupport.setSelected(form, "male", true);
        SwingTestSupport.setText(form, "input_password", "   ");
        SwingTestSupport.setText(form, "confirm_password", "   ");

        SwingTestSupport.click(form, "confirm");

        assertFalse(TestDatabaseSupport.studentExists("   "),
                "Whitespace-only userId must be rejected");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-007", description = "Malformed email and non-numeric contact number are not validated")
    void aiTc18_invalidEmailAndAlphabeticContactRejected() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValid(form, "2300105");
        SwingTestSupport.setText(form, "personal_email", "omar@");
        SwingTestSupport.setText(form, "contact_number", "abc123");

        SwingTestSupport.click(form, "confirm");

        assertFalse(TestDatabaseSupport.studentExists("2300105"),
                "Invalid email and non-numeric contact number must be rejected");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-007", description = "Year 1 paired with Year-3-only Summer semester is accepted")
    void aiTc19_year1WithSummerSemesterRejected() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValid(form, "2300106");
        SwingTestSupport.selectItem(form, "year", "Year 1");
        SwingTestSupport.selectItem(form, "semester", "Summer (For Year 3 only)");

        SwingTestSupport.click(form, "confirm");

        assertFalse(TestDatabaseSupport.studentExists("2300106"),
                "Year 1 + Summer combination must be rejected");
    }

    @Test
    void aiTc20_boundaryLastNameLengths99And100Accepted() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        String name99 = "A".repeat(99);
        populateValid(form, "2300107");
        SwingTestSupport.setText(form, "last_name", name99);
        SwingTestSupport.click(form, "confirm");
        assertEquals(name99, TestDatabaseSupport.getStudentString("2300107", "last_name"));

        SwingTestSupport.clearCapturedDialogs();
        String name100 = "B".repeat(100);
        populateValid(form, "2300108");
        SwingTestSupport.setText(form, "last_name", name100);
        SwingTestSupport.click(form, "confirm");
        assertEquals(name100, TestDatabaseSupport.getStudentString("2300108", "last_name"));
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-007", description = "Over-length last_name (L+1=101) shows generic 'Error' instead of validation message")
    void aiTc21_boundaryLastNameLength101ShowsValidationMessage() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValid(form, "2300109");
        SwingTestSupport.setText(form, "last_name", "C".repeat(101));

        SwingTestSupport.click(form, "confirm");

        assertFalse(TestDatabaseSupport.studentExists("2300109"));
        assertFalse(SwingTestSupport.getCapturedDialogs().contains("Error"),
                "Over-length input should return descriptive validation error, not raw 'Error'");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-007", description = "Over-length userId (51 chars > VARCHAR(50)) shows raw 'Error'")
    void aiTc22_boundaryUserIdLength50AcceptedAnd51RejectedCleanly() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        String id50 = "2".repeat(50);
        populateValid(form, id50);
        SwingTestSupport.click(form, "confirm");
        assertTrue(TestDatabaseSupport.studentExists(id50), "50-char userId boundary should be accepted");

        SwingTestSupport.clearCapturedDialogs();
        String id51 = "3".repeat(51);
        populateValid(form, id51);
        SwingTestSupport.click(form, "confirm");
        assertFalse(TestDatabaseSupport.studentExists(id51));
        assertFalse(SwingTestSupport.getCapturedDialogs().contains("Error"),
                "51-char userId must show clear validation error, not raw 'Error'");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-001", description = "Apostrophe in last_name breaks SQL INSERT string concatenation")
    void aiTc23_apostropheInNamePersistsSafelyWithoutSqlError() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        populateValid(form, "2300110");
        SwingTestSupport.setText(form, "last_name", "O'Connor");

        SwingTestSupport.click(form, "confirm");

        assertEquals("O'Connor", TestDatabaseSupport.getStudentString("2300110", "last_name"),
                "Names containing apostrophes should be parameterized and stored safely");
    }

    @Test
    @Tag("known-defect")
    @KnownDefect(id = "DEF-011", description = "register.confirmActionPerformed hard-codes 'BSCpE' instead of reading course JComboBox")
    void aiTc24_courseComboSelectionShouldBePersisted() throws Exception {
        register form = SwingTestSupport.onEdtGet(register::new);
        SwingTestSupport.onEdt(() -> {
            try {
                Field f = register.class.getDeclaredField("course");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                JComboBox<String> combo = (JComboBox<String>) f.get(form);
                combo.addItem("BSCS");
                combo.setSelectedItem("BSCS");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        populateValid(form, "2300111");
        SwingTestSupport.selectItem(form, "course", "BSCS");

        SwingTestSupport.click(form, "confirm");

        assertEquals("BSCS", TestDatabaseSupport.getStudentString("2300111", "course"),
                "Selected course combo box item should persist rather than hard-coded 'BSCpE'");
    }
}
