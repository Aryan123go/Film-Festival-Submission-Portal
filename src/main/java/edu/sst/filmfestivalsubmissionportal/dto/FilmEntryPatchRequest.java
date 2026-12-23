package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.List;

/** Setters run only for supplied fields. Explicit null becomes an invalid value, so it gets a 400. */
public class FilmEntryPatchRequest {
    @Size(min = 2, max = 100)
    private String title;
    public String getTitle() { return title; }
    public void setTitle(String v) { title = v == null ? "" : v.strip(); }

    @Size(min = 5, max = 1000)
    private String synopsis;
    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String v) { synopsis = v == null ? "" : v.strip(); }

    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;
    public List<String> getTags() { return tags; }
    public void setTags(List<String> v) { tags = v == null ? List.of("") : Trim.list(v); }

    @Positive
    private Long filmmakerId;
    public Long getFilmmakerId() { return filmmakerId; }
    public void setFilmmakerId(Long v) { filmmakerId = v == null ? 0L : v; }
}
