package com.example.demo.student;

import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(controllers = StudentController.class)
@AutoConfigureMockMvc(addFilters = false)
@ExtendWith(MockitoExtension.class)
public class StudentControllerTest {
    final Student student1 = new Student(
            "Jamila",
            "jamila@gmail.com",
            Gender.FEMALE
    );

    final Student student2 = new Student(
            "Armin",
            "armin@gmail.com",
            Gender.MALE
    );
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private StudentService studentService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testAddingAStudent() throws Exception {
        given(
                studentService.addStudent(ArgumentMatchers.any())
        )
                .willAnswer(
                        invocationOnMock -> invocationOnMock.getArgument(0)
                );
        ResultActions response = mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student1))
        );

        response
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.name", CoreMatchers.is(student1.getName())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email", CoreMatchers.is(student1.getEmail())));
    }

    @Test
    public void getAllStudentsReturnsAllStudents() throws Exception {
        final List listOfStudents = List.of(student1, student2);
        when(studentService.getAllStudents()).thenReturn(listOfStudents);
        ResultActions response = mockMvc
                .perform(
                        get("/api/v1/students")
                                .contentType(MediaType.APPLICATION_JSON)
                );
        response
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers.is(listOfStudents.size())));

    }

    @Test
    public void testReturningASpecificStudent() throws Exception {
        final Long studentId = 1L;
        when(studentService.getStudentById(studentId)).thenReturn(student2);


        ResultActions response = mockMvc.perform(get("/api/v1/students/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student2))
        );

        response
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.name", CoreMatchers.is(student2.getName())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email", CoreMatchers.is(student2.getEmail())));
    }

    @Test
    public void testUpdatingASpecificStudent() throws Exception {
        final Long studentId = 1L;
        when(studentService.updateStudent(student1, studentId)).thenReturn(student1);


        ResultActions response = mockMvc.perform(put("/api/v1/students/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student1))
        );

        response
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.name", CoreMatchers.is(student1.getName())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email", CoreMatchers.is(student1.getEmail())));
    }

    @Test
    public void testDeletingASpecificStudent() throws Exception {
        final Long studentId = 1L;
        doNothing().when(studentService).deleteStudent(studentId);

        ResultActions response = mockMvc.perform(delete("/api/v1/students/1")
                .contentType(MediaType.APPLICATION_JSON));

        response
                .andExpect(MockMvcResultMatchers.status().isOk());
    }
}