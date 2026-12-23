package edu.sst.peertutoringexchange.dto;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record TutorProfileReplaceRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 1000) String bio,
        @NotEmpty Set<@NotBlank @Size(max = 50) String> tags) {
}