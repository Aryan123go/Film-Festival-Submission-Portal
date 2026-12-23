package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import edu.sst.filmfestivalsubmissionportal.exception.*;
import java.util.LinkedHashSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public FilmmakerProfilePageResponse findAll(int page, int size) {
        return toPage(repository.findAll(pageable(page, size)), page, size);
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
        apply(profile, request.getName(), request.getEmail(), request.getBio(), request.getTags());
        return save(profile);
    }

    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse searchByTag(String tag, int page, int size) {
        if (tag.isBlank()) {
            throw new InvalidRequestException("tag must not be blank");
        }
        return toPage(repository.findDistinctByTag(tag.strip(), pageable(page, size)), page, size);
    }

    private FilmmakerProfile get(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new FilmmakerProfileNotFoundException(id));
    }

    // Null means "keep the current value". Create and replace never pass null (validated).
    private void apply(FilmmakerProfile profile, String name, String email, String bio, List<String> tags) {
        if (email != null) {
            String normalized = email.trim().toLowerCase(Locale.ROOT);
            repository.findByEmailIgnoreCase(normalized)
                    .filter(other -> !other.getId().equals(profile.getId()))
                    .ifPresent(other -> { throw new DuplicateFilmmakerProfileEmailException(); });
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
            throw new DuplicateFilmmakerProfileEmailException(); // two requests used the same email at once
        }
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile p) {
        return new FilmmakerProfileResponse(p.getId(), p.getName(), p.getEmail(), p.getBio(),
                new LinkedHashSet<>(p.getTags()));
    }

    // Very large page numbers are capped so the database offset cannot overflow.
    private Pageable pageable(int page, int size) {
        return PageRequest.of(Math.min(page, Integer.MAX_VALUE / size), size, Sort.by("id").ascending());
    }

    private FilmmakerProfilePageResponse toPage(Page<FilmmakerProfile> result, int page, int size) {
        boolean empty = result.getTotalElements() == 0;
        return new FilmmakerProfilePageResponse(result.getContent().stream().map(this::toResponse).toList(), page, size,
                result.getTotalElements(), result.getTotalPages(),
                empty || page == 0, empty || result.isLast());
    }
}
