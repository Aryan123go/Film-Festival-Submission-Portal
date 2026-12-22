package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

/** A null or omitted field is left unchanged. An empty tags array clears the tags. */
public record FilmmakerProfilePatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String name,
        @Pattern(regexp = "(?s).*\\S.*") @Email @Size(max = 255) String email,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String bio,
        Set<@NotBlank @Size(max = 255) String> tags) {
}
