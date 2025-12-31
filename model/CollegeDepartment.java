package et.edu.dilla.dulib.model;

import java.util.ArrayList;
import java.util.List;

public record CollegeDepartment(String college, List<String> departments) {
    
    // Made mutable to support adding new colleges/departments at runtime
    public static final List<CollegeDepartment> DILLA_UNIVERSITY_COLLEGES = new ArrayList<>(List.of(
        new CollegeDepartment("College of Natural and Computational Sciences", new ArrayList<>(List.of(
            "Department of Computer Science",
            "Department of Mathematics",
            "Department of Physics",
            "Department of Chemistry",
            "Department of Biology",
            "Department of Statistics"
        ))),
        new CollegeDepartment("College of Social Sciences and Humanities", new ArrayList<>(List.of(
            "Department of Sociology",
            "Department of Anthropology",
            "Department of History",
            "Department of Geography",
            "Department of Political Science",
            "Department of Psychology",
            "Department of Philosophy"
        ))),
        new CollegeDepartment("College of Business and Economics", new ArrayList<>(List.of(
            "Department of Accounting and Finance",
            "Department of Management",
            "Department of Economics",
            "Department of Marketing Management",
            "Department of Public Administration"
        ))),
        new CollegeDepartment("College of Agriculture", new ArrayList<>(List.of(
            "Department of Plant Science",
            "Department of Animal Science",
            "Department of Soil Science",
            "Department of Agricultural Economics",
            "Department of Horticulture"
        ))),
        new CollegeDepartment("College of Health Sciences", new ArrayList<>(List.of(
            "Department of Public Health",
            "Department of Nursing",
            "Department of Medical Laboratory Science",
            "Department of Pharmacy",
            "Department of Medicine"
        ))),
        new CollegeDepartment("College of Engineering and Technology", new ArrayList<>(List.of(
            "Department of Civil Engineering",
            "Department of Electrical Engineering",
            "Department of Mechanical Engineering",
            "Department of Chemical Engineering",
            "Department of Computer Engineering",
            "Department of Architecture",
            "Department of Computer Science"
        ))),
        new CollegeDepartment("College of Law", new ArrayList<>(List.of(
            "Department of Law",
            "Department of Criminal Justice"
        ))),
        new CollegeDepartment("College of Education", new ArrayList<>(List.of(
            "Department of Educational Planning and Management",
            "Department of Curriculum and Instruction",
            "Department of Educational Psychology",
            "Department of Adult Education"
        )))
    ));
}
