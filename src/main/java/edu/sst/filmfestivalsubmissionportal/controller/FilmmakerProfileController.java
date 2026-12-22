package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import jakarta.validation.Valid;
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
    public FilmmakerProfileResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public FilmmakerProfileResponse replace(@PathVariable Long id,
            @Valid @RequestBody FilmmakerProfileReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmmakerProfileResponse patch(@PathVariable Long id,
            @Valid @RequestBody FilmmakerProfilePatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public List<FilmmakerProfileResponse> searchByTag(@RequestParam String tag) {
        return service.searchByTag(tag);
    }
}
