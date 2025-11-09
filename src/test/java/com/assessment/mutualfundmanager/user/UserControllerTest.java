package com.assessment.mutualfundmanager.user;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.assessment.mutualfundmanager.user.dto.UserRequest;
import com.assessment.mutualfundmanager.user.dto.UserResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock private UserService userService;

    @InjectMocks private UserController userController;

    private UserRequest validUserRequest;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        validUserRequest =
                new UserRequest("First", "User", "test@example.com", "test.user", "Password@123");

        userResponse =
                new UserResponse(1L, "test.user", "First", "User", "test@example.com", false);
    }

    @Test
    void whenValidUserRequest_thenReturnCreatedStatusWithUserResponse() {
        when(userService.registerUser(any(UserRequest.class))).thenReturn(userResponse);

        ResponseEntity<UserResponse> response = userController.registerUser(validUserRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("test.user", response.getBody().username());
        assertEquals("First", response.getBody().firstName());
        assertEquals("User", response.getBody().lastName());
        assertEquals("test@example.com", response.getBody().email());
        assertFalse(response.getBody().isAdmin());

        verify(userService, times(1)).registerUser(any(UserRequest.class));
    }

    @Test
    void whenUserRegistrationCalled_thenInvokeServiceRegisterUserMethod() {
        when(userService.registerUser(any(UserRequest.class))).thenReturn(userResponse);

        userController.registerUser(validUserRequest);

        verify(userService, times(1)).registerUser(validUserRequest);
    }

    @Test
    void whenGetAllUsers_thenReturnOkStatusWithUserList() {
        UserResponse user1 =
                new UserResponse(1L, "test.user", "First", "User", "test@example.com", false);
        UserResponse user2 =
                new UserResponse(
                        2L, "another.user", "Another", "User", "another@example.com", true);
        List<UserResponse> users = Arrays.asList(user1, user2);

        when(userService.getAllUsers()).thenReturn(users);

        ResponseEntity<List<UserResponse>> response = userController.getAllUsers();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("test.user", response.getBody().get(0).username());
        assertEquals("another.user", response.getBody().get(1).username());

        verify(userService, times(1)).getAllUsers();
    }

    @Test
    void whenGetAllUsersCalled_thenInvokeServiceGetAllUsersMethod() {
        when(userService.getAllUsers()).thenReturn(Arrays.asList());

        ResponseEntity<List<UserResponse>> response = userController.getAllUsers();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(userService, times(1)).getAllUsers();
    }

    @Test
    void whenGetUserByExistingUsername_thenReturnOkStatusWithUserResponse() {
        String username = "test.user";
        when(userService.getUserByUsername(username)).thenReturn(userResponse);

        ResponseEntity<UserResponse> response = userController.getUserByUsername(username);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("test.user", response.getBody().username());

        verify(userService, times(1)).getUserByUsername(username);
    }

    @Test
    void whenGetUserByUsername_thenInvokeServiceWithCorrectUsername() {
        String username = "test.user";
        when(userService.getUserByUsername(username)).thenReturn(userResponse);

        userController.getUserByUsername(username);

        verify(userService, times(1)).getUserByUsername(eq(username));
    }

    @Test
    void whenDeleteExistingUser_thenReturnNoContentStatus() {
        String username = "test.user";
        doNothing().when(userService).deleteUserByUsername(username);

        ResponseEntity<Void> response = userController.deleteUser(username);

        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        verify(userService, times(1)).deleteUserByUsername(username);
    }

    @Test
    void whenDeleteUser_thenInvokeServiceWithCorrectUsername() {
        String username = "test.user";
        doNothing().when(userService).deleteUserByUsername(username);

        userController.deleteUser(username);

        verify(userService, times(1)).deleteUserByUsername(eq(username));
    }

    @Test
    void whenAddExistingUserAsAdmin_thenReturnOkStatusWithUserResponse() {
        String username = "test.user";
        UserResponse adminUserResponse =
                new UserResponse(1L, "test.user", "First", "User", "test@example.com", true);
        when(userService.addAsAdmin(username)).thenReturn(adminUserResponse);

        ResponseEntity<UserResponse> response = userController.addAsAdmin(username);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isAdmin());

        verify(userService, times(1)).addAsAdmin(username);
    }

    @Test
    void whenAddAsAdmin_thenInvokeServiceWithCorrectUsername() {
        String username = "test.user";
        when(userService.addAsAdmin(username)).thenReturn(userResponse);

        userController.addAsAdmin(username);

        verify(userService, times(1)).addAsAdmin(eq(username));
    }

    @Test
    void whenAddAsAdminCalled_thenReturnUserResponseWithAdminTrue() {
        String username = "test.user";
        UserResponse adminUserResponse =
                new UserResponse(1L, "test.user", "First", "User", "test@example.com", true);
        when(userService.addAsAdmin(username)).thenReturn(adminUserResponse);

        ResponseEntity<UserResponse> response = userController.addAsAdmin(username);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isAdmin());
        assertEquals("test.user", response.getBody().username());

        verify(userService, times(1)).addAsAdmin(username);
    }
}
