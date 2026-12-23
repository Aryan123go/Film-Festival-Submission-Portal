package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class FilmmakerProfileController {
    private final FilmmakerProfileService service;

    public FilmmakerProfileController(FilmmakerProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FilmmakerProfileResponse create(@Valid @RequestBody FilmmakerProfileCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<FilmmakerProfileResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public FilmmakerProfileResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public FilmmakerProfileResponse replace(@PathVariable @Positive Long id,
            @Valid @RequestBody FilmmakerProfileReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmmakerProfileResponse patch(@PathVariable @Positive Long id,
            @Valid @RequestBody FilmmakerProfilePatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public List<FilmmakerProfileResponse> searchByTag(@RequestParam
            @Pattern(regexp = "(?s)\\s*\\S(.{0,38}\\S)?\\s*", message = "must be 1 to 40 characters") String tag) {
        return service.searchByTag(tag);
    }
}
