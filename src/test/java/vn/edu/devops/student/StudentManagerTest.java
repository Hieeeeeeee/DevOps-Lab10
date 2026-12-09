package vn.edu.devops.student;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureObservability
@Transactional
class StudentManagerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void listsSeedData() throws Exception {
        mvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.data[0].studentId").value("SV001"));
    }

    @Test
    void looksUpIdAndReturnsNotFoundForMissingStudent() throws Exception {
        mvc.perform(get("/api/students/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").value("SV001"));
        mvc.perform(get("/api/students/999")).andExpect(status().isNotFound());
    }

    @Test
    void createsAndFindsNewStudent() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"SV010\",\"name\":\"Do Thu Ha\",\"age\":20,\"grade\":\"K21\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
        mvc.perform(get("/api/students/search").param("q", "thu ha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.data[0].studentId").value("SV010"));
    }

    @Test
    void updatesStudentAndDeletesIt() throws Exception {
        mvc.perform(put("/api/students/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"SV001\",\"name\":\"Updated name\",\"age\":22}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Updated name"));
        mvc.perform(delete("/api/students/1")).andExpect(status().isOk());
        mvc.perform(get("/api/students/1")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"SV021\",\"name\":\" \",\"age\":-10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateStudentCode() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"SV001\",\"name\":\"Duplicate\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void exposesApiHealthAndPrometheusMetrics() throws Exception {
        mvc.perform(get("/api/students/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/prometheus")).andExpect(status().isOk())
                .andExpect(content().string(containsString("jvm_memory_used_bytes")));
    }
}
