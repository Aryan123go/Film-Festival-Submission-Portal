package edu.sst.filmfestivalsubmissionportal.exception;

public class DuplicateFilmmakerProfileEmailException extends RuntimeException {
    public DuplicateFilmmakerProfileEmailException() { super("Contact email already in use"); }
}
