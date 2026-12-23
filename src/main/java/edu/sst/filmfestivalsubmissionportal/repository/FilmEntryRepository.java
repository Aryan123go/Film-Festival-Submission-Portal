package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {
    @Query(value = "select distinct e from FilmEntry e join e.tags t where lower(t) = lower(:tag)",
            countQuery = "select count(distinct e) from FilmEntry e join e.tags t where lower(t) = lower(:tag)")
    Page<FilmEntry> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<FilmEntry> findByOwner_Id(Long ownerId, Pageable pageable);
}
