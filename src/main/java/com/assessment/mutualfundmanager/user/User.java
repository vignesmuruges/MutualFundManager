package com.assessment.mutualfundmanager.user;

import jakarta.persistence.*;

import com.assessment.mutualfundmanager.user.dto.UserRequest;
import com.assessment.mutualfundmanager.user.dto.UserResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "mfm_user")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    private String firstName;
    private String lastName;
    private String email;
    private boolean isAdmin;
    private boolean isActive = true;

    public static User buildUserFrom(UserRequest userRequest) {
        return User.builder()
                .username(userRequest.username())
                .firstName(userRequest.firstName())
                .lastName(userRequest.lastName())
                .email(userRequest.email())
                .isAdmin(userRequest.isAdmin())
                .password(userRequest.password())
                .build();
    }

    public UserResponse toUserResponse() {
        return new UserResponse(
                this.getId(),
                this.getFirstName(),
                this.getLastName(),
                this.getEmail(),
                this.isAdmin());
    }
}
