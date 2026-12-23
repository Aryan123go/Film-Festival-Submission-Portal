package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.*;
import java.util.List;

/** Setters run only for supplied fields. Explicit null becomes an invalid value, so it gets a 400. */
public class FilmmakerProfilePatchRequest {
    @Size(min = 2, max = 100)
    private String name;
    public String getName() { return name; }
    public void setName(String v) { name = v == null ? "" : v.strip(); }

    @Email @Size(min = 3, max = 254)
    private String email;
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v == null ? "" : v.strip(); }

    @Size(min = 5, max = 1000)
    private String bio;
    public String getBio() { return bio; }
    public void setBio(String v) { bio = v == null ? "" : v.strip(); }

    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;
    public List<String> getTags() { return tags; }
    public void setTags(List<String> v) { tags = v == null ? List.of("") : Trim.list(v); }
}
