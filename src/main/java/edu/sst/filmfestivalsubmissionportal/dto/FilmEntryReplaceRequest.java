package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record FilmEntryReplaceRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 2000) String synopsis,
        @NotNull Set<@NotBlank @Size(max = 255) String> tags,
        @NotNull Long filmmakerId) {
}
