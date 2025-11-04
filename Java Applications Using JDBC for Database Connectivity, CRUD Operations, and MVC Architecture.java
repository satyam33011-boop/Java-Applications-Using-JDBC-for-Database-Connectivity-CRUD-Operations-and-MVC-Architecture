import java.sql.*;
import java.util.*;

// ==================== MODEL ====================
class Student {
    private int studentID;
    private String name;
    private String department;
    private double marks;

    public Student(int studentID, String name, String department, double marks) {
        this.studentID = studentID;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    public int getStudentID() { return studentID; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double getMarks() { return marks; }
}

// ==================== CONTROLLER ====================
class StudentDAO {
    private Connection conn;

    public StudentDAO(Connection conn) {
        this.conn = conn;
    }

    public void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO Student (StudentID, Name, Department, Marks) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, s.getStudentID());
        ps.setString(2, s.getName());
        ps.setString(3, s.getDepartment());
        ps.setDouble(4, s.getMarks());
        ps.executeUpdate();
        System.out.println("✅ Student added successfully!");
    }

    public void viewAllStudents() throws SQLException {
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM Student");
        System.out.println("\n--- Student Records ---");
        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("StudentID") +
                    ", Name: " + rs.getString("Name") +
                    ", Dept: " + rs.getString("Department") +
                    ", Marks: " + rs.getDouble("Marks"));
        }
    }

    public void updateStudent(int id, double marks) throws SQLException {
        String sql = "UPDATE Student SET Marks=? WHERE StudentID=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setDouble(1, marks);
        ps.setInt(2, id);
        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("✅ Student updated successfully!");
        else
            System.out.println("❌ Student not found!");
    }

    public void deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM Student WHERE StudentID=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("✅ Student deleted successfully!");
        else
            System.out.println("❌ Student not found!");
    }
}

// ==================== MAIN APP ====================
public class JDBCMiniProject {

    static final String URL = "jdbc:mysql://localhost:3306/college_db";
    static final String USER = "root";     // change if needed
    static final String PASS = "root";     // change to your MySQL password
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            System.out.println("✅ Database connected successfully!");

            int mainChoice;
            do {
                System.out.println("\n====== MAIN MENU ======");
                System.out.println("1. Fetch Employee Data");
                System.out.println("2. Product CRUD Operations");
                System.out.println("3. Student Management (MVC)");
                System.out.println("4. Exit");
                System.out.print("Enter your choice: ");
                mainChoice = Integer.parseInt(sc.nextLine());

                switch (mainChoice) {
                    case 1:
                        fetchEmployeeData(conn);
                        break;
                    case 2:
                        productCRUD(conn);
                        break;
                    case 3:
                        studentMVC(conn);
                        break;
                    case 4:
                        System.out.println("Exiting program... Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice!");
                }
            } while (mainChoice != 4);

        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
        }
    }

    // ---------- PART (a): Fetch Employee Data ----------
    public static void fetchEmployeeData(Connection conn) {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM Employee");
            System.out.println("\n--- Employee Table Data ---");
            while (rs.next()) {
                System.out.println("EmpID: " + rs.getInt("EmpID") +
                        ", Name: " + rs.getString("Name") +
                        ", Salary: " + rs.getDouble("Salary"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching data: " + e.getMessage());
        }
    }

    // ---------- PART (b): CRUD on Product Table ----------
    public static void productCRUD(Connection conn) {
        int choice;
        try {
            conn.setAutoCommit(false);

            do {
                System.out.println("\n--- Product Management ---");
                System.out.println("1. Add Product");
                System.out.println("2. View Products");
                System.out.println("3. Update Product");
                System.out.println("4. Delete Product");
                System.out.println("5. Back");
                System.out.print("Enter choice: ");
                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        System.out.print("Enter Product ID: ");
                        int pid = Integer.parseInt(sc.nextLine());
                        System.out.print("Enter Product Name: ");
                        String pname = sc.nextLine();
                        System.out.print("Enter Price: ");
                        double price = Double.parseDouble(sc.nextLine());
                        System.out.print("Enter Quantity: ");
                        int qty = Integer.parseInt(sc.nextLine());

                        PreparedStatement ps1 = conn.prepareStatement("INSERT INTO Product VALUES (?, ?, ?, ?)");
                        ps1.setInt(1, pid);
                        ps1.setString(2, pname);
                        ps1.setDouble(3, price);
                        ps1.setInt(4, qty);
                        ps1.executeUpdate();
                        conn.commit();
                        System.out.println("✅ Product added!");
                        break;

                    case 2:
                        Statement st = conn.createStatement();
                        ResultSet rs = st.executeQuery("SELECT * FROM Product");
                        System.out.println("\n--- Product Records ---");
                        while (rs.next()) {
                            System.out.println("ID: " + rs.getInt("ProductID") +
                                    ", Name: " + rs.getString("ProductName") +
                                    ", Price: " + rs.getDouble("Price") +
                                    ", Qty: " + rs.getInt("Quantity"));
                        }
                        break;

                    case 3:
                        System.out.print("Enter Product ID to update: ");
                        int upid = Integer.parseInt(sc.nextLine());
                        System.out.print("Enter new Price: ");
                        double newPrice = Double.parseDouble(sc.nextLine());

                        PreparedStatement ps2 = conn.prepareStatement("UPDATE Product SET Price=? WHERE ProductID=?");
                        ps2.setDouble(1, newPrice);
                        ps2.setInt(2, upid);
                        int rowsUpdated = ps2.executeUpdate();
                        if (rowsUpdated > 0) {
                            conn.commit();
                            System.out.println("✅ Product updated!");
                        } else {
                            System.out.println("❌ Product not found!");
                        }
                        break;

                    case 4:
                        System.out.print("Enter Product ID to delete: ");
                        int delid = Integer.parseInt(sc.nextLine());
                        PreparedStatement ps3 = conn.prepareStatement("DELETE FROM Product WHERE ProductID=?");
                        ps3.setInt(1, delid);
                        int rowsDeleted = ps3.executeUpdate();
                        if (rowsDeleted > 0) {
                            conn.commit();
                            System.out.println("✅ Product deleted!");
                        } else {
                            System.out.println("❌ Product not found!");
                        }
                        break;

                    case 5:
                        System.out.println("Returning to main menu...");
                        break;

                    default:
                        System.out.println("Invalid option!");
                }

            } while (choice != 5);

        } catch (SQLException e) {
            try {
                conn.rollback();
                System.out.println("⚠️ Transaction rolled back due to error!");
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ---------- PART (c): Student Management (MVC) ----------
    public static void studentMVC(Connection conn) {
        StudentDAO dao = new StudentDAO(conn);
        int choice;
        do {
            System.out.println("\n--- Student Management (MVC) ---");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Update Student Marks");
            System.out.println("4. Delete Student");
            System.out.println("5. Back");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine());

            try {
                switch (choice) {
                    case 1:
                        System.out.print("Enter ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Department: ");
                        String dept = sc.nextLine();
                        System.out.print("Enter Marks: ");
                        double marks = Double.parseDouble(sc.nextLine());
                        dao.addStudent(new Student(id, name, dept, marks));
                        break;
                    case 2:
                        dao.viewAllStudents();
                        break;
                    case 3:
                        System.out.print("Enter Student ID to update: ");
                        int uid = Integer.parseInt(sc.nextLine());
                        System.out.print("Enter new Marks: ");
                        double newMarks = Double.parseDouble(sc.nextLine());
                        dao.updateStudent(uid, newMarks);
                        break;
                    case 4:
                        System.out.print("Enter Student ID to delete: ");
                        int did = Integer.parseInt(sc.nextLine());
                        dao.deleteStudent(did);
                        break;
                    case 5:
                        System.out.println("Returning to main menu...");
                        break;
                    default:
                        System.out.println("Invalid option!");
                }
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 5);
    }
}
