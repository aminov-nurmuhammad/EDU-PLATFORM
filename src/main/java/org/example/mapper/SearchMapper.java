package org.example.mapper;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.entity.Course;
import org.example.entity.TeacherProfile;
import org.example.entity.User;
import org.example.response.CourseSummaryDto;
import org.example.response.TeacherSummaryDto;
import org.example.response.UserSummaryDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SearchMapper {

    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;

    public List<CourseSummaryDto> toCourseSearchResults(List<Course> courses, String searchQuery) {
        if (courses == null) {
            return List.of();
        }

        return courses.stream()
                .map(courseMapper::toCourseSummaryDto)
                .collect(Collectors.toList());
    }

    public List<TeacherSummaryDto> toTeacherSearchResults(List<TeacherProfile> teachers, String searchQuery) {
        if (teachers == null) {
            return List.of();
        }

        return teachers.stream()
                .map(teacherMapper::toTeacherSummaryDto)
                .collect(Collectors.toList());
    }

    public List<UserSummaryDto> toUserSearchResults(List<User> users, String searchQuery) {
        if (users == null) {
            return List.of();
        }

        return users.stream()
                .map(userMapper::toUserSummaryDto)
                .collect(Collectors.toList());
    }

    public SearchResultSummary createSearchResultSummary(String query,
                                                       Long totalCourses, 
                                                       Long totalTeachers, 
                                                       Long totalUsers) {
        return SearchResultSummary.builder()
                .query(query)
                .totalResults(totalCourses + totalTeachers + totalUsers)
                .courseCount(totalCourses)
                .teacherCount(totalTeachers)
                .userCount(totalUsers)
                .build();
    }

    @Getter
    public static class SearchResultSummary {
        private String query;
        private Long totalResults;
        private Long courseCount;
        private Long teacherCount;
        private Long userCount;

        public static SearchResultSummaryBuilder builder() {
            return new SearchResultSummaryBuilder();
        }

        public static class SearchResultSummaryBuilder {
            private final SearchResultSummary summary = new SearchResultSummary();

            public SearchResultSummaryBuilder query(String query) {
                summary.query = query;
                return this;
            }

            public SearchResultSummaryBuilder totalResults(Long totalResults) {
                summary.totalResults = totalResults;
                return this;
            }

            public SearchResultSummaryBuilder courseCount(Long courseCount) {
                summary.courseCount = courseCount;
                return this;
            }

            public SearchResultSummaryBuilder teacherCount(Long teacherCount) {
                summary.teacherCount = teacherCount;
                return this;
            }

            public SearchResultSummaryBuilder userCount(Long userCount) {
                summary.userCount = userCount;
                return this;
            }

            public SearchResultSummary build() {
                return summary;
            }
        }

    }
}

