package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

/** A null or omitted field is left unchanged. An empty tags array clears the tags. */
public record FilmEntryPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String title,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String synopsis,
        Set<@NotBlank @Size(max = 255) String> tags,
        Long filmmakerId) {
}
