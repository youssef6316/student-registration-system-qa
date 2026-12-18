package student_reg;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the isolated in-memory H2 (MySQL-mode) database schema and
 * deterministic U1-U8 / bscpe_syllabus fixtures for automated tests.
 */
public final class TestDatabaseSupport {

    private static final String DEFAULT_URL =
            "jdbc:h2:mem:student_reg;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=YEAR;DB_CLOSE_DELAY=-1";

    private TestDatabaseSupport() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String pass = System.getenv("DB_PASSWORD");
        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
            user = "sa";
            pass = "";
        }
        return DriverManager.getConnection(url, user, pass);
    }

    public static void resetAndSeed() throws SQLException {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS student_registration ("
                    + "id VARCHAR(50) PRIMARY KEY,"
                    + "password VARCHAR(100),"
                    + "access_type INT,"
                    + "last_name VARCHAR(100),"
                    + "first_name VARCHAR(100),"
                    + "middle_name VARCHAR(100),"
                    + "sex VARCHAR(20),"
                    + "course VARCHAR(50),"
                    + "dept VARCHAR(50),"
                    + "enrolling_status INT,"
                    + "plm_email VARCHAR(150),"
                    + "personal_email VARCHAR(150),"
                    + "contact_number VARCHAR(50),"
                    + "last_edit VARCHAR(50),"
                    + "current_year VARCHAR(50),"
                    + "current_sem VARCHAR(50),"
                    + "enroll_year VARCHAR(50),"
                    + "enroll_sem VARCHAR(50)"
                    + ")");

            st.execute("CREATE TABLE IF NOT EXISTS bscpe_syllabus ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "`year` VARCHAR(50),"
                    + "semester VARCHAR(50),"
                    + "subject_code VARCHAR(50),"
                    + "subject_title VARCHAR(150),"
                    + "units VARCHAR(20),"
                    + "precoreq VARCHAR(100)"
                    + ")");

            st.execute("DELETE FROM student_registration");
            st.execute("DELETE FROM bscpe_syllabus");

            st.execute("INSERT INTO student_registration VALUES "
                    + "('2300001','Pass@123',1,'Santos','Juan','Cruz','Male','BSCpE','CET',0,"
                    + "'juan.santos@plm.edu.ph','juan@gmail.com','09171234561','11-25-2026','Year 1','1st Semester',NULL,NULL),"
                    + "('2300002','Pass@123',1,'Reyes','Maria','Clara','Female','BSCpE','CET',0,"
                    + "'maria.reyes@plm.edu.ph','maria@gmail.com','09171234562','11-25-2026','Year 2','2nd Semester',NULL,NULL),"
                    + "('2300003','Pass@123',1,'Lim','Carlo','Tan','Male','BSCpE','CET',0,"
                    + "'carlo.lim@plm.edu.ph','carlo@gmail.com','09171234563','11-25-2026','Year 3','2nd Semester',NULL,NULL),"
                    + "('2300004','Pass@123',1,'Gomez','Ana','Luna','Female','BSCpE','CET',0,"
                    + "'ana.gomez@plm.edu.ph','ana@gmail.com','09171234564','11-25-2026','Year 3','Summer (For Year 3 only)',NULL,NULL),"
                    + "('2300005','Pass@123',1,'Torres','Mark','Lee','Male','BSCpE','CET',0,"
                    + "'mark.torres@plm.edu.ph','mark@gmail.com','09171234565','11-25-2026','Year 4','2nd Semester',NULL,NULL),"
                    + "('2300006','Pass@123',1,'Diaz','Sofia','Ramos','Female','BSCpE','CET',1,"
                    + "'sofia.diaz@plm.edu.ph','sofia@gmail.com','09171234566','11-25-2026','Year 1','2nd Semester','Year 1','2nd Semester'),"
                    + "('2300007','Pass@123',2,'Bautista','Elena','Vega','Female','BSCpE','CET',0,"
                    + "'elena.bautista@plm.edu.ph','elena@gmail.com','09171234567','11-25-2026','Year 2','1st Semester',NULL,NULL),"
                    + "('2300008','Pass@123',1,'Mendoza','Lucas','Ong','Male','BSCpE','CET',2,"
                    + "'lucas.mendoza@plm.edu.ph','lucas@gmail.com','09171234568','11-25-2026','Year 1','1st Semester',NULL,NULL)");

            st.execute("INSERT INTO bscpe_syllabus (`year`, semester, subject_code, subject_title, units, precoreq) VALUES "
                    + "('Year 1','1st Semester','CPE101','Computer Engineering as a Discipline','1','None'),"
                    + "('Year 1','2nd Semester','CPE102','Programming Logic and Design','3','CPE101'),"
                    + "('Year 1','2nd Semester','MATH102','Calculus 2','3','MATH101'),"
                    + "('Year 2','1st Semester','CPE201','Data Structures and Algorithms','3','CPE102'),"
                    + "('Year 2','2nd Semester','CPE202','Computer Architecture','3','CPE201'),"
                    + "('Year 3','1st Semester','CPE301','Operating Systems','3','CPE202'),"
                    + "('Year 3','2nd Semester','CPE302','Embedded Systems','3','CPE301'),"
                    + "('Year 3','Summer (For Year 3 only)','CPE303','On-the-Job Training','3','CPE302'),"
                    + "('Year 4','1st Semester','CPE401','CpE Practice and Design 1','3','CPE303'),"
                    + "('Year 4','2nd Semester','CPE402','CpE Practice and Design 2','3','CPE401')");
        }
    }

    public static boolean studentExists(String id) throws SQLException {
        return countStudentsById(id) > 0;
    }

    public static int countStudentsById(String id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM student_registration WHERE id = ?")) {
            pst.setString(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public static String getStudentString(String id, String column) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT " + column + " FROM student_registration WHERE id = ?")) {
            pst.setString(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public static Integer getStudentInt(String id, String column) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT " + column + " FROM student_registration WHERE id = ?")) {
            pst.setString(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int val = rs.getInt(1);
                return rs.wasNull() ? null : val;
            }
        }
    }
}
