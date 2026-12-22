package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class FilmEntryService {
    private final FilmEntryRepository entries;
    private final FilmmakerProfileRepository profiles;

    public FilmEntryService(FilmEntryRepository entries, FilmmakerProfileRepository profiles) {
        this.entries = entries;
        this.profiles = profiles;
    }

    public FilmEntryResponse create(FilmEntryCreateRequest r) {
        FilmEntry entry = new FilmEntry();
        apply(entry, r.title(), r.synopsis(), r.tags(), r.filmmakerId());
        return toResponse(entries.save(entry));
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findAll() {
        return toResponses(entries.findAll());
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        return toResponse(get(id));
    }

    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest r) {
        FilmEntry entry = get(id);
        apply(entry, r.title(), r.synopsis(), r.tags(), r.filmmakerId());
        return toResponse(entry);
    }

    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest r) {
        FilmEntry entry = get(id);
        apply(entry, r.title(), r.synopsis(), r.tags(), r.filmmakerId());
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> searchByTag(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        }
        return toResponses(entries.findDistinctByTag(tag.trim()));
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId);
        return toResponses(entries.findByOwner_Id(ownerId));
    }

    private FilmEntry get(Long id) {
        return entries.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
    }

    private FilmmakerProfile getOwner(Long id) {
        return profiles.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    // Null means "keep the current value". Create and replace never pass null (validated).
    private void apply(FilmEntry entry, String title, String synopsis, Set<String> tags, Long ownerId) {
        if (ownerId != null) entry.setOwner(getOwner(ownerId));
        if (title != null) entry.setTitle(title.trim());
        if (synopsis != null) entry.setSynopsis(synopsis.trim());
        if (tags != null) {
            entry.setTags(tags.stream().map(String::trim)
                    .collect(Collectors.toCollection(LinkedHashSet::new)));
        }
    }

    private List<FilmEntryResponse> toResponses(List<FilmEntry> list) {
        return list.stream().map(this::toResponse).toList();
    }

    private FilmEntryResponse toResponse(FilmEntry e) {
        return new FilmEntryResponse(e.getId(), e.getTitle(), e.getSynopsis(),
                new LinkedHashSet<>(e.getTags()), e.getOwner().getId());
    }
}
