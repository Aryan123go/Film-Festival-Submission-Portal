package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

final class Trim {
    static String text(String s) { return s == null ? null : s.strip(); }
    static List<String> list(List<String> l) { return l == null ? null : l.stream().map(Trim::text).toList(); }
}
