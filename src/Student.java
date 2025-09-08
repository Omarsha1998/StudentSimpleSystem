public class Student extends Person {
    private String department;
    private boolean active; 

    public Student(String name, String studentId, String department, String activeStr) {
        super(name, studentId);
        this.department = department;
        this.active = activeStr.equals("1"); 
    }

    public void displayInfo() {
        System.out.println("=== STUDENT INFORMATION ===");
        System.out.println("Student ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Department: " + department);
        System.out.println("Active: " + active); 
    }

    public String getPersonType() {
        return "Student";
    }

    public String getDepartment() {
        return department;
    }
}
