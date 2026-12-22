package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class FilmmakerProfileService {
    private final FilmmakerProfileRepository repository;

    public FilmmakerProfileService(FilmmakerProfileRepository repository) {
        this.repository = repository;
    }

    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        FilmmakerProfile profile = new FilmmakerProfile();
        apply(profile, request.name(), request.email(), request.bio(), request.tags());
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        return toResponse(get(id));
    }

    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile profile = get(id);
        apply(profile, request.name(), request.email(), request.bio(), request.tags());
        return save(profile);
    }

    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        FilmmakerProfile profile = get(id);
        apply(profile, request.name(), request.email(), request.bio(), request.tags());
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        }
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private FilmmakerProfile get(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    // Null means "keep the current value". Create and replace never pass null (validated).
    private void apply(FilmmakerProfile profile, String name, String email, String bio, Set<String> tags) {
        if (email != null) {
            String normalized = email.trim().toLowerCase(Locale.ROOT);
            repository.findByEmailIgnoreCase(normalized)
                    .filter(other -> !other.getId().equals(profile.getId()))
                    .ifPresent(other -> { throw emailConflict(); });
            profile.setEmail(normalized);
        }
        if (name != null) profile.setName(name.trim());
        if (bio != null) profile.setBio(bio.trim());
        if (tags != null) {
            profile.setTags(tags.stream().map(String::trim)
                    .collect(Collectors.toCollection(LinkedHashSet::new)));
        }
    }

    private FilmmakerProfileResponse save(FilmmakerProfile profile) {
        try {
            return toResponse(repository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException e) {
            throw emailConflict(); // two requests used the same email at once
        }
    }

    private ResponseStatusException emailConflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile p) {
        return new FilmmakerProfileResponse(p.getId(), p.getName(), p.getEmail(), p.getBio(),
                new LinkedHashSet<>(p.getTags()));
    }
}
