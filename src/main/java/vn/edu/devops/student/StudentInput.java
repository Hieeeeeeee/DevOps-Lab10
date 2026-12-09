package vn.edu.devops.student;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentInput(
        @NotBlank @Size(max = 30) String studentId,
        @NotBlank @Size(max = 120) String name,
        @Min(1) @Max(120) Integer age,
        @Size(max = 30) String grade
) {
}
