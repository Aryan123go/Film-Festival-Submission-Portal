package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record FilmmakerProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 5, max = 1000) String bio,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tags) {
    public FilmmakerProfileReplaceRequest {
        name = Trim.text(name);
        email = Trim.text(email);
        bio = Trim.text(bio);
        tags = Trim.list(tags);
    }
}
