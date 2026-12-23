package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import edu.sst.filmfestivalsubmissionportal.exception.*;
import java.util.LinkedHashSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public FilmEntryPageResponse findAll(int page, int size) {
        return toPage(entries.findAll(pageable(page, size)), page, size);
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
        apply(entry, r.getTitle(), r.getSynopsis(), r.getTags(), r.getFilmmakerId());
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse searchByTag(String tag, int page, int size) {
        if (tag.isBlank()) {
            throw new InvalidRequestException("tag must not be blank");
        }
        return toPage(entries.findDistinctByTag(tag.strip(), pageable(page, size)), page, size);
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwner(ownerId);
        return toPage(entries.findByOwner_Id(ownerId, pageable(page, size)), page, size);
    }

    private FilmEntry get(Long id) {
        return entries.findById(id).orElseThrow(
                () -> new FilmEntryNotFoundException(id));
    }

    private FilmmakerProfile getOwner(Long id) {
        return profiles.findById(id).orElseThrow(
                () -> new FilmmakerProfileNotFoundException(id));
    }

    // Null means "keep the current value". Create and replace never pass null (validated).
    private void apply(FilmEntry entry, String title, String synopsis, List<String> tags, Long ownerId) {
        if (ownerId != null) entry.setOwner(getOwner(ownerId));
        if (title != null) entry.setTitle(title.trim());
        if (synopsis != null) entry.setSynopsis(synopsis.trim());
        if (tags != null) {
            entry.setTags(tags.stream().map(String::trim)
                    .collect(Collectors.toCollection(LinkedHashSet::new)));
        }
    }

    private FilmEntryResponse toResponse(FilmEntry e) {
        return new FilmEntryResponse(e.getId(), e.getTitle(), e.getSynopsis(),
                new LinkedHashSet<>(e.getTags()), e.getOwner().getId());
    }

    // Very large page numbers are capped so the database offset cannot overflow.
    private Pageable pageable(int page, int size) {
        return PageRequest.of(Math.min(page, Integer.MAX_VALUE / size), size, Sort.by("id").ascending());
    }

    private FilmEntryPageResponse toPage(Page<FilmEntry> result, int page, int size) {
        boolean empty = result.getTotalElements() == 0;
        return new FilmEntryPageResponse(result.getContent().stream().map(this::toResponse).toList(), page, size,
                result.getTotalElements(), result.getTotalPages(),
                empty || page == 0, empty || result.isLast());
    }
}
