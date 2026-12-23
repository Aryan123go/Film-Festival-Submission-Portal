package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
public class FilmEntryController {
    private final FilmEntryService service;

    public FilmEntryController(FilmEntryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FilmEntryResponse create(@Valid @RequestBody FilmEntryCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<FilmEntryResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public FilmEntryResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public FilmEntryResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody FilmEntryReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmEntryResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody FilmEntryPatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public List<FilmEntryResponse> searchByTag(@RequestParam
            @Pattern(regexp = "(?s)\\s*\\S(.{0,38}\\S)?\\s*", message = "must be 1 to 40 characters") String tag) {
        return service.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<FilmEntryResponse> findByOwnerId(@PathVariable @Positive Long ownerId) {
        return service.findByOwnerId(ownerId);
    }
}
