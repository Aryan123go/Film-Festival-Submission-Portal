package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record FilmmakerProfileCreateRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 2000) String bio,
        @NotNull Set<@NotBlank @Size(max = 255) String> tags) {
}
