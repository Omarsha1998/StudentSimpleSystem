class StudentMenu extends DatabaseConnection {
	
	public StudentMenu() {
        try {
            connect();
            statement = conn.createStatement();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void showMainMenu() {
        while (true) {
        	 System.out.println("\nMAIN MENU");
             System.out.println("1. Add New Student");
             System.out.println("2. View All Students");
             System.out.println("3. Search Student");
             System.out.println("4. Remove Student");
             System.out.println("5. Update Student");
             System.out.println("6. Exit"); 
             System.out.print("Choose an option: ");
            
            int choice = StudentManagementSystem.scanner.nextInt();
            StudentManagementSystem.scanner.nextLine();
            
            switch (choice) {
	            case 1:
	                addNewStudent();
	                break;
	            case 2:
	                getAllStudents();
	                break;
	            case 3:
	                searchStudent();
	                break;
	            case 4:
	                removeStudent();
	                break;
	            case 5:
	                updateStudent();
	                break;
	            case 6:
	                System.out.println("Thank you for using Student Management System!");
	                return;
	            default:
	                System.out.println("Invalid option. Please try again.");
	        }
        }
    }

    public void getCourses() {
        System.out.println("\nAVAILABLE COURSES");
        query = "SELECT * FROM Courses WHERE Active = 1";

        try {
            result = statement.executeQuery(query);

            if (!result.isBeforeFirst()) {
                System.out.println("No courses found.");
                return;
            }

            while (result.next()) {
                int id = result.getInt("id");
                String courseName = result.getString("CourseDescription");
                System.out.println(id + ". " + courseName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addNewStudent() {
        System.out.println("\nADD NEW STUDENT");
        
        // First, show available courses (departments)
        System.out.println("Available Departments:");
        java.util.List<Course> courses = new java.util.ArrayList<>();
        
        query = "SELECT * FROM Courses WHERE Active = 1";
        try {
            result = statement.executeQuery(query);
            
            if (!result.isBeforeFirst()) {
                System.out.println("No departments available.");
                return;
            }
            
            while (result.next()) {
                int id = result.getInt("id");
                String courseCode = result.getString("CourseId");
                String courseName = result.getString("CourseDescription");
                
                courses.add(new Course(id, courseCode, courseName));
                System.out.println(id + ". " + courseName);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // Let user choose department
        System.out.print("Select department number: ");
        int departmentChoice = StudentManagementSystem.scanner.nextInt();
        StudentManagementSystem.scanner.nextLine(); // consume newline

        Course selectedDepartment = null;
        for (Course course : courses) {
            if (course.getId() == departmentChoice) {
                selectedDepartment = course;
                break;
            }
        }

        if (selectedDepartment == null) {
            System.out.println("Invalid department selection!");
            return;
        }

        System.out.print("Enter student name: ");
        String studentName = StudentManagementSystem.scanner.nextLine();

        String studentId = generateStudentId();
        
        String active = "1";

        Person newStudent = new Student(studentName, studentId, selectedDepartment.getCourseId(), active);

        if (insertStudent((Student) newStudent)) {
            System.out.println("\n✓ Student added successfully!");
            newStudent.displayInfo();
        } else {
            System.out.println("✗ Failed to add student.");
        }
    }

    private String generateStudentId() {
        java.time.LocalDate currentDate = java.time.LocalDate.now();
        String yearMonth = currentDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));
        
        query = "SELECT StudentId FROM Students WHERE StudentId LIKE '" + yearMonth + "%' ORDER BY StudentId DESC LIMIT 1";
        
        try {
            result = statement.executeQuery(query);
            
            int sequenceNumber = 1;
            if (result.next()) {
                String lastId = result.getString("StudentId");
                if (lastId != null && lastId.startsWith(yearMonth)) {
                    String sequencePart = lastId.substring(6); 
                    sequenceNumber = Integer.parseInt(sequencePart) + 1;
                }
            }
            
            return yearMonth + String.format("%04d", sequenceNumber);
            
        } catch (Exception e) {
            e.printStackTrace();
            return yearMonth + "0001";
        }
    }

    private boolean insertStudent(Student student) {
        query = "INSERT INTO Students (StudentName, StudentId, Department) VALUES (?, ?, ?)";
        
        try {
            pstmnt = conn.prepareStatement(query);
            pstmnt.setString(1, student.getName());
            pstmnt.setString(2, student.getId());
            pstmnt.setString(3, student.getDepartment());
            
            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    

    private void getAllStudents() {
        System.out.println("\nALL STUDENTS");
        query = "SELECT s.*, c.CourseDescription FROM Students s " + 
        		"LEFT JOIN Courses c ON s.Department = c.CourseId " +
        		"WHERE s.Active = 1 ORDER BY s.StudentName";
        		;
        
        try {
            result = statement.executeQuery(query);
            
            if (!result.isBeforeFirst()) {
                System.out.println("No students found.");
                return;
            }
            
            System.out.printf("%-5s %-12s %-20s %-25s %-12s%n", 
                "ID", "Student ID", "Name", "Department", "Active");
            System.out.println("=".repeat(73));
            
            while (result.next()) {
                int id = result.getInt("Id");
                String studentId = result.getString("StudentId");
                String name = result.getString("StudentName");
                String department = result.getString("CourseDescription");
                boolean active = result.getBoolean("Active");
                
                
                System.out.printf("%-5d %-12s %-20s %-25s %-12s%n", 
                    id, studentId, name, department, active);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchStudent() {
        System.out.println("\n=== SEARCH STUDENT ===");
        System.out.print("Enter Student ID or Name: ");
        String searchTerm = StudentManagementSystem.scanner.nextLine();
        
        query = "SELECT s.*, c.CourseDescription FROM Students s " + 
        		"LEFT JOIN Courses c ON s.Department = c.CourseId " +
        		"WHERE StudentId = ? OR StudentName LIKE ?";
        		;
        
        try {
            pstmnt = conn.prepareStatement(query);
            pstmnt.setString(1, searchTerm);
            pstmnt.setString(2, "%" + searchTerm + "%");
            
            result = pstmnt.executeQuery();
            
            if (!result.isBeforeFirst()) {
                System.out.println("No student found with the given criteria.");
                return;
            }
            
            System.out.println("Search Results:");
            System.out.println("=".repeat(60));
            
            while (result.next()) {
                String studentId = result.getString("StudentId");
                String name = result.getString("StudentName");
                String department = result.getString("CourseDescription");
                String active = result.getString("Active");

                Student foundStudent = new Student(name, studentId, department, active);
                foundStudent.displayInfo();
                
                System.out.println("-".repeat(40));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
    
   private void removeStudent() {
	   System.out.println("\n=== REMOVE ACTIVE STUDENT ===");
       System.out.print("Enter Student ID to remove: ");
       String studentId = StudentManagementSystem.scanner.nextLine();
       
       query = "SELECT s.*, c.CourseDescription FROM Students s " + 
       		"LEFT JOIN Courses c ON s.Department = c.CourseId " +
       		"WHERE s.StudentId = ? AND s.Active = 1";
       		;
       
//       query = "SELECT * FROM Students WHERE StudentId = ? AND Active = 1";
       
       try {
           pstmnt = conn.prepareStatement(query);
           pstmnt.setString(1, studentId);
           result = pstmnt.executeQuery();
           
           if (!result.next()) {
               System.out.println("✗ No active student found with ID: " + studentId);
               return;
           }
           
           String studentName = result.getString("StudentName");
           String department = result.getString("CourseDescription");
           
           System.out.println("Student Found:");
           System.out.println("ID: " + studentId);
           System.out.println("Name: " + studentName);
           System.out.println("Department: " + department);
           System.out.print("Are you sure you want to remove this student? (y/n): ");
           
           String confirmation = StudentManagementSystem.scanner.nextLine().toLowerCase();
           
           if (confirmation.equals("y") || confirmation.equals("yes")) {
               String updateQuery = "UPDATE Students SET Active = 0 WHERE StudentId = ?";
               pstmnt = conn.prepareStatement(updateQuery);
               pstmnt.setString(1, studentId);
               
               int rowsAffected = pstmnt.executeUpdate();
               
               if (rowsAffected > 0) {
                   System.out.println("✓ Student removed successfully!");
               } else {
                   System.out.println("✗ Failed to remove student.");
               }
           } else {
               System.out.println("Remove operation cancelled.");
           }
           
       } catch (Exception e) {
           e.printStackTrace();
       }
   }
   
   private void updateStudent() {
       System.out.println("\n=== UPDATE STUDENT ===");
       System.out.print("Enter Student ID to update: ");
       String studentId = StudentManagementSystem.scanner.nextLine();
       
       query = "SELECT s.*, c.CourseDescription FROM Students s " + 
          		"LEFT JOIN Courses c ON s.Department = c.CourseId " +
          		"WHERE s.StudentId = ? AND s.Active = 1";
          		;
       
//       query = "SELECT * FROM Students WHERE StudentId = ? AND Active = 1";
       
       try {
           pstmnt = conn.prepareStatement(query);
           pstmnt.setString(1, studentId);
           result = pstmnt.executeQuery();
           
           if (!result.next()) {
               System.out.println("✗ No active student found with ID: " + studentId);
               return;
           }
           
           String currentName = result.getString("StudentName");
           String currentDepartment = result.getString("CourseDescription");
           String currentCourseId = result.getString("CourseDescription");
           
           System.out.println("\nCurrent Student Information:");
           System.out.println("ID: " + studentId);
           System.out.println("Name: " + currentName);
           System.out.println("Department: " + currentDepartment);
           
           System.out.println("\nWhat would you like to update?");
           System.out.println("1. Name");
           System.out.println("2. Course/Department");
           System.out.println("3. Cancel");
           System.out.print("Choose an option (1-3): ");
           
           int updateChoice = StudentManagementSystem.scanner.nextInt();
           StudentManagementSystem.scanner.nextLine(); // consume newline
           
           switch (updateChoice) {
               case 1:
                   updateStudentName(studentId, currentName);
                   break;
               case 2:
                   updateStudentCourse(studentId, currentDepartment);
                   break;
               case 3:
                   System.out.println("Update cancelled.");
                   return;
               default:
                   System.out.println("Invalid option.");
                   return;
           }
           
       } catch (Exception e) {
           e.printStackTrace();
       }
   }
   // Helper method to update student name
   private void updateStudentName(String studentId, String currentName) {
       System.out.print("Enter new name (current: " + currentName + "): ");
       String newName = StudentManagementSystem.scanner.nextLine();
       
       if (newName.trim().isEmpty()) {
           System.out.println("Name cannot be empty.");
           return;
       }
       
       query = "UPDATE Students SET StudentName = ? WHERE StudentId = ? AND Active = 1";
       
       try {
           pstmnt = conn.prepareStatement(query);
           pstmnt.setString(1, newName);
           pstmnt.setString(2, studentId);
           
           int rowsAffected = pstmnt.executeUpdate();
           
           if (rowsAffected > 0) {
               System.out.println("✓ Student name updated successfully!");
               System.out.println("Old name: " + currentName);
               System.out.println("New name: " + newName);
           } else {
               System.out.println("✗ Failed to update student name.");
           }
           
       } catch (Exception e) {
           e.printStackTrace();
       }
   }

   private void updateStudentCourse(String studentId, String currentDepartment) {
       System.out.println("Available Departments:");
       java.util.List<Course> courses = new java.util.ArrayList<>();
       
       query = "SELECT * FROM Courses WHERE Active = 1";
       try {
           result = statement.executeQuery(query);
           
           if (!result.isBeforeFirst()) {
               System.out.println("No departments available.");
               return;
           }
           
           while (result.next()) {
               int id = result.getInt("id");
               String courseCode = result.getString("CourseId");
               String courseName = result.getString("CourseDescription");
               
               courses.add(new Course(id, courseCode, courseName));
               System.out.println(id + ". " + courseName);
           }
       } catch (Exception e) {
           e.printStackTrace();
           return;
       }

       System.out.print("Select new department number: ");
       int departmentChoice = StudentManagementSystem.scanner.nextInt();
       StudentManagementSystem.scanner.nextLine(); // consume newline

       Course selectedDepartment = null;
       for (Course course : courses) {
           if (course.getId() == departmentChoice) {
               selectedDepartment = course;
               break;
           }
       }

       if (selectedDepartment == null) {
           System.out.println("Invalid department selection!");
           return;
       }

       query = "UPDATE Students SET Department = ?, Department = ? WHERE StudentId = ? AND Active = 1";
       
       try {
    	   pstmnt = conn.prepareStatement(query);
           pstmnt.setString(1, selectedDepartment.getCourseName());
           pstmnt.setString(2, selectedDepartment.getCourseId());
           pstmnt.setString(3, studentId);
           
           int rowsAffected = pstmnt.executeUpdate();
           
           if (rowsAffected > 0) {
               System.out.println("✓ Student course/department updated successfully!");
               System.out.println("Old department: " + currentDepartment);
               System.out.println("New department: " + selectedDepartment.getCourseName());
           } else {
               System.out.println("✗ Failed to update student course/department.");
           }
           
       } catch (Exception e) {
           e.printStackTrace();
       }
   }
}