package com.assessment.mutualfundmanager.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import org.junit.jupiter.api.Test;

import com.assessment.mutualfundmanager.user.dto.UserRequest;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class UserIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;

    @Autowired private UserRepository userRepository;

    @Test
    void whenRegisterUser_thenUserIsCreated() throws Exception {
        UserRequest userRequest =
                new UserRequest(
                        "Integration",
                        "Test",
                        "integration@test.com",
                        "integration.user",
                        "Password@123");

        mockMvc.perform(
                        post("/api/user/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("integration.user"))
                .andExpect(jsonPath("$.firstName").value("Integration"))
                .andExpect(jsonPath("$.lastName").value("Test"))
                .andExpect(jsonPath("$.email").value("integration@test.com"))
                .andExpect(jsonPath("$.isAdmin").value(false));
    }

    @Test
    void whenRegisterDuplicateUser_thenReturnBadRequest() throws Exception {
        UserRequest userRequest =
                new UserRequest(
                        "Integration",
                        "Test",
                        "integration@test.com",
                        "integration.user",
                        "Password@123");

        mockMvc.perform(
                post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)));

        mockMvc.perform(
                        post("/api/user/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }

    @Test
    @WithMockUser(
            username = "admin",
            roles = {"ADMIN"})
    void whenGetAllUsers_thenReturnUsersList() throws Exception {
        User user1 =
                User.builder()
                        .username("user1")
                        .password("password")
                        .firstName("User")
                        .lastName("One")
                        .email("user1@test.com")
                        .isAdmin(false)
                        .isActive(true)
                        .build();

        User user2 =
                User.builder()
                        .username("user2")
                        .password("password")
                        .firstName("User")
                        .lastName("Two")
                        .email("user2@test.com")
                        .isAdmin(false)
                        .isActive(true)
                        .build();

        userRepository.save(user1);
        userRepository.save(user2);

        mockMvc.perform(get("/api/user/all").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[?(@.username == 'user1')].firstName").value("User"))
                .andExpect(jsonPath("$[?(@.username == 'user2')].firstName").value("User"));
    }

    @Test
    @WithMockUser(
            username = "admin",
            roles = {"ADMIN"})
    void whenGetUserByUsername_thenReturnUser() throws Exception {
        mockMvc.perform(get("/api/user/testuser").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.lastName").value("User"));
    }

    @Test
    @WithMockUser(
            username = "admin",
            roles = {"ADMIN"})
    void whenDeleteUser_thenUserIsDeactivated() throws Exception {
        User user =
                User.builder()
                        .username("todelete")
                        .password("password")
                        .firstName("To")
                        .lastName("Delete")
                        .email("delete@test.com")
                        .isAdmin(false)
                        .isActive(true)
                        .build();

        userRepository.save(user);

        mockMvc.perform(delete("/api/user/todelete").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/user/todelete").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(
            username = "admin",
            roles = {"ADMIN"})
    void whenAddUserAsAdmin_thenUserIsAdmin() throws Exception {
        User user =
                User.builder()
                        .username("regularuser")
                        .password("password")
                        .firstName("Regular")
                        .lastName("User")
                        .email("regular@test.com")
                        .isAdmin(false)
                        .isActive(true)
                        .build();

        userRepository.save(user);

        mockMvc.perform(
                        post("/api/user/add-as-admin/regularuser")
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("regularuser"))
                .andExpect(jsonPath("$.isAdmin").value(true));
    }
}
