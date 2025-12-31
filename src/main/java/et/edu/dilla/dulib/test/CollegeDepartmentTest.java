package et.edu.dilla.dulib.test;

import et.edu.dilla.dulib.model.CollegeDepartment;

public class CollegeDepartmentTest {
    
    public static void main(String[] args) {
        System.out.println("College Department Structure Test:");
        System.out.println();
        
        System.out.println("Available Colleges and Departments:");
        for (CollegeDepartment college : CollegeDepartment.DILLA_UNIVERSITY_COLLEGES) {
            System.out.println("College: " + college.college());
            for (String department : college.departments()) {
                System.out.println("  - " + department);
            }
            System.out.println();
        }
        
        System.out.println("Total Colleges: " + CollegeDepartment.DILLA_UNIVERSITY_COLLEGES.size());
    }
}
