package vn.edu.devops.student;

import jakarta.validation.Valid;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/students")
class StudentController {
    private final StudentRepository students;

    StudentController(StudentRepository students) {
        this.students = students;
    }

    @GetMapping
    Map<String, Object> list() {
        List<Student> result = students.findAll(Sort.by("id"));
        return Map.of("success", true, "data", result, "total", result.size());
    }

    @GetMapping("/{id}")
    Map<String, Object> get(@PathVariable Long id) {
        return Map.of("success", true, "data", requireStudent(id));
    }

    @PostMapping
    ResponseEntity<Map<String, Object>> create(@Valid @RequestBody StudentInput input) {
        Student saved = students.saveAndFlush(new Student(input));
        return ResponseEntity.created(URI.create("/api/students/" + saved.getId()))
                .body(Map.of("success", true, "data", saved));
    }

    @PutMapping("/{id}")
    Map<String, Object> update(@PathVariable Long id, @Valid @RequestBody StudentInput input) {
        Student student = requireStudent(id);
        student.update(input);
        return Map.of("success", true, "data", students.saveAndFlush(student));
    }

    @DeleteMapping("/{id}")
    Map<String, Object> delete(@PathVariable Long id) {
        students.delete(requireStudent(id));
        return Map.of("success", true, "message", "Student deleted");
    }

    @GetMapping("/search")
    Map<String, Object> search(@RequestParam String q) {
        List<Student> result = students.findByNameContainingIgnoreCaseOrderById(q.strip());
        return Map.of("success", true, "data", result, "keyword", q, "count", result.size());
    }

    @GetMapping("/health")
    Map<String, Object> health() {
        return Map.of("status", "UP", "service", "student-manager", "timestamp", Instant.now());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Map<String, Object>> conflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("success", false, "message", "studentId already exists"));
    }

    private Student requireStudent(Long id) {
        return students.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }
}
