package vn.edu.devops.student;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String studentId;

    @Column(nullable = false, length = 120)
    private String name;

    private Integer age;

    @Column(length = 30)
    private String grade;

    protected Student() {
    }

    Student(StudentInput input) {
        update(input);
    }

    void update(StudentInput input) {
        studentId = input.studentId().strip();
        name = input.name().strip();
        age = input.age();
        grade = input.grade() == null ? null : input.grade().strip();
    }

    public Long getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public Integer getAge() {
        return age;
    }

    public String getGrade() {
        return grade;
    }
}
