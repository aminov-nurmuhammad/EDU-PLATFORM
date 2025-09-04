package org.example.service;

import org.example.repository.CourseRepository;
import org.example.repository.TeacherProfileRepository;
import org.example.response.CourseSummaryDto;
import org.example.response.TeacherSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchService {
    private final CourseRepository courseRepository;
    private final TeacherProfileRepository teacherProfileRepository;

    public List<CourseSummaryDto> quickCourseSearch(String q, int limit) {
        return courseRepository.quickSearchByKeyword(q, limit).stream().map(CourseSummaryDto::fromEntity).collect(Collectors.toList());
    }

    public List<TeacherSummaryDto> quickTeacherSearch(String q, int limit) {
        return teacherProfileRepository
                .quickSearch(q, PageRequest.of(0, limit))
                .stream()
                .map(TeacherSummaryDto::fromEntity)
                .collect(Collectors.toList());
    }
}