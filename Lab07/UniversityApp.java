import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

class Student {
    private final int id;
    private final String name;
    private final int age;
    private final String groupName;

    public Student(int id, String name, int age, String groupName) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.groupName = groupName;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGroupName() { return groupName; }

    @Override
    public String toString() {
        return name + " (" + groupName + ")";
    }
}

class Course {
    private final int id;
    private final String title;
    private final int credits;

    public Course(int id, String title, int credits) {
        this.id = id;
        this.title = title;
        this.credits = credits;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }

    @Override
    public String toString() {
        return title + " (" + credits + " кр.)";
    }
}

class StudentDAO {
    private final Connection conn;

    public StudentDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Student> getAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT id, name, age, group_name FROM students ORDER BY id";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("group_name")
                ));
            }
        }
        return list;
    }
}

class CourseDAO {
    private final Connection conn;

    public CourseDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Course> getAll() throws SQLException {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT id, title, credits FROM courses ORDER BY id";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Course(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getInt("credits")
                ));
            }
        }
        return list;
    }
}

class EnrollmentDAO {
    private final Connection conn;

    public EnrollmentDAO(Connection conn) {
        this.conn = conn;
    }

    public void enroll(int studentId, int courseId) throws SQLException {
        String sql = "INSERT IGNORE INTO enrollments (student_id, course_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }

    public void remove(int studentId, int courseId) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }

    public List<Object[]> getReportRows() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql =
                "SELECT s.name, s.group_name, c.title, c.credits " +
                "FROM enrollments e " +
                "JOIN students s ON s.id = e.student_id " +
                "JOIN courses c ON c.id = e.course_id " +
                "ORDER BY s.name, c.title";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("name"),
                        rs.getString("group_name"),
                        rs.getString("title"),
                        rs.getInt("credits")
                });
            }
        }
        return rows;
    }
}

public class UniversityApp extends JFrame {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/university?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;
    private final EnrollmentDAO enrollmentDAO;

    private final JComboBox<Student> studentBox = new JComboBox<>();
    private final JComboBox<Course> courseBox = new JComboBox<>();
    private final DefaultTableModel tableModel;

    public UniversityApp(Connection conn) throws SQLException {
        super("Университет - записи студентов на курсы (JDBC + MySQL)");
        this.studentDAO = new StudentDAO(conn);
        this.courseDAO = new CourseDAO(conn);
        this.enrollmentDAO = new EnrollmentDAO(conn);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        String[] columns = {"Имя студента", "Группа", "Курс", "Кредиты"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Студент:"));
        controls.add(studentBox);
        controls.add(new JLabel("Курс:"));
        controls.add(courseBox);

        JButton enrollBtn = new JButton("Записать на курс");
        JButton removeBtn = new JButton("Удалить с курса");
        JButton refreshBtn = new JButton("Обновить");

        enrollBtn.addActionListener(e -> onEnroll());
        removeBtn.addActionListener(e -> onRemove());
        refreshBtn.addActionListener(e -> safeReload());

        controls.add(enrollBtn);
        controls.add(removeBtn);
        controls.add(refreshBtn);
        add(controls, BorderLayout.SOUTH);

        loadSelectors();
        reloadTable();
    }

    private void loadSelectors() throws SQLException {
        studentBox.removeAllItems();
        for (Student s : studentDAO.getAll()) {
            studentBox.addItem(s);
        }
        courseBox.removeAllItems();
        for (Course c : courseDAO.getAll()) {
            courseBox.addItem(c);
        }
    }

    private void reloadTable() throws SQLException {
        tableModel.setRowCount(0);
        for (Object[] row : enrollmentDAO.getReportRows()) {
            tableModel.addRow(row);
        }
    }

    private void safeReload() {
        try {
            loadSelectors();
            reloadTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка БД: " + ex.getMessage());
        }
    }

    private void onEnroll() {
        Student s = (Student) studentBox.getSelectedItem();
        Course c = (Course) courseBox.getSelectedItem();
        if (s == null || c == null) return;
        try {
            enrollmentDAO.enroll(s.getId(), c.getId());
            reloadTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка записи: " + ex.getMessage());
        }
    }

    private void onRemove() {
        Student s = (Student) studentBox.getSelectedItem();
        Course c = (Course) courseBox.getSelectedItem();
        if (s == null || c == null) return;
        try {
            enrollmentDAO.remove(s.getId(), c.getId());
            reloadTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка удаления: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                UniversityApp app = new UniversityApp(conn);
                app.setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Не удалось подключиться к MySQL: " + ex.getMessage());
            }
        });
    }
}
