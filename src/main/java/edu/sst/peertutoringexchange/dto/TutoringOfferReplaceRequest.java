package edu.sst.peertutoringexchange.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TutoringOfferReplaceRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 1000) String description,
        @NotEmpty Set<@NotBlank @Size(max = 50) String> tags,
        @NotNull @Positive Long tutorId) {
}