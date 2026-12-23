package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record FilmEntryReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String title,
        @NotBlank @Size(min = 5, max = 1000) String synopsis,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tags,
        @NotNull @Positive Long filmmakerId) {
    public FilmEntryReplaceRequest {
        title = Trim.text(title);
        synopsis = Trim.text(synopsis);
        tags = Trim.list(tags);
    }
}
