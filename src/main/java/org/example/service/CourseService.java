package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.*;
import org.example.entity.Module;
import org.example.entity.enums.CourseStatus;
import org.example.entity.enums.CourseType;
import org.example.entity.enums.Language;
import org.example.repository.*;
import org.example.request.*;
import org.example.response.*;
import org.example.util.JwtService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final RatingReviewRepository ratingRepository;
    private final SavedCourseRepository savedCourseRepository;
    private final CoursePurchaseRepository purchaseRepository;
    private final JwtService jwtService;
    private final TeacherProfileRepository teacherProfileRepository;
    private final SubCategoryRepository subCategoryRepository;

    @Transactional
    public CourseDto createCourse(CreateCourseRequest request) {
        User current = jwtService.getCurrentUser();
        TeacherProfile teacher = teacherProfileRepository.findByUser(current).orElseThrow(() -> new IllegalArgumentException("Only teachers can create courses"));
        Course c = new Course();
        c.setTeacher(teacher);
        c.setTitle(request.getTitle());
        c.setDescription(request.getDescription());
        c.setPrice(request.getPrice() == null ? BigDecimal.ZERO : request.getPrice());
        c.setType(c.getPrice().compareTo(BigDecimal.ZERO) == 0 ? CourseType.FREE : CourseType.PAID);
        c.setLanguage(request.getLanguage());
        c.setHashtags(request.getHashtags() == null ? new ArrayList<>() : request.getHashtags());
        c.setWhatsYouGet(request.getWhatsYouGet() == null ? new ArrayList<>() : request.getWhatsYouGet());
        c.setForWhom(request.getForWhom() == null ? new ArrayList<>() : request.getForWhom());
        c.setStatus(CourseStatus.DRAFT);
        if (request.getSubCategoryIds() != null) {
            List<SubCategory> subs = subCategoryRepository.findAllById(request.getSubCategoryIds());
            c.setSubCategories(new HashSet<>(subs));
        }
        c.setCreatedAt(Instant.now());
        courseRepository.save(c);
        return CourseDto.fromEntity(c);
    }

    @Transactional
    public CourseDto updateCourse(Long id, UpdateCourseRequest request) {
        Course c = courseRepository.findById(id).orElseThrow();
        if (request.getTitle() != null) c.setTitle(request.getTitle());
        if (request.getDescription() != null) c.setDescription(request.getDescription());
        if (request.getPrice() != null) {
            c.setPrice(request.getPrice());
            c.setType(request.getPrice().compareTo(BigDecimal.ZERO) == 0 ? CourseType.FREE : CourseType.PAID);
        }
        if (request.getHashtags() != null) c.setHashtags(request.getHashtags());
        c.setUpdatedAt(Instant.now());
        courseRepository.save(c);
        return CourseDto.fromEntity(c);
    }

    public CourseDto getCourseWithDetails(Long id) {
        Course c = courseRepository.findByIdWithModulesAndLessons(id).orElseThrow();
        return CourseDto.fromEntity(c);
    }

    public PageDto<CourseSummaryDto> searchCourses(String q, List<Long> subCatIds, Language language, String topFilter, int page, int size, String sortBy, Double priceMin, Double priceMax, List<Integer> starFilter) {
        Pageable p = PageRequest.of(page, size);
        Page<Course> pg = courseRepository.search(q, subCatIds, language, topFilter, p, priceMin, priceMax, starFilter);
        List<CourseSummaryDto> dtos = pg.getContent().stream().map(CourseSummaryDto::fromEntity).collect(Collectors.toList());
        return new PageDto<>(dtos, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }

    @Transactional
    public void requestPublish(Long id) {
        Course c = courseRepository.findById(id).orElseThrow();
        c.setStatus(CourseStatus.PENDING_REVIEW);
        c.setRequestedForReviewAt(Instant.now());
        courseRepository.save(c);
    }

    @Transactional
    public void unpublishCourse(Long id) {
        Course c = courseRepository.findById(id).orElseThrow();
        c.setStatus(CourseStatus.DRAFT);
        courseRepository.save(c);
    }

    @Transactional
    public ModuleDto addModule(Long courseId, CreateModuleRequest request) {
        Course c = courseRepository.findByIdWithModules(courseId).orElseThrow();
        Module m = new Module();
        m.setCourse(c);
        m.setTitle(request.getTitle());
        m.setDescription(request.getDescription());
        int idx = c.getModules() == null ? 1 : c.getModules().size() + 1;
        m.setOrderIndex(idx);
        moduleRepository.save(m);
        c.getModules().add(m);
        courseRepository.save(c);
        return ModuleDto.fromEntity(m);
    }

    @Transactional
    public void reorderModules(Long courseId, ReorderModulesRequest request) {
        Course c = courseRepository.findByIdWithModules(courseId).orElseThrow();
        Map<Long, Integer> map = request.getOrderMap();
        c.getModules().forEach(m -> {
            if (map.containsKey(m.getId())) m.setOrderIndex(map.get(m.getId()));
        });
        c.getModules().sort(Comparator.comparingInt(Module::getOrderIndex));
        moduleRepository.saveAll(c.getModules());
    }

    public List<CourseSummaryDto> recommendSimilarCourses(Long id, int limit) {
        Course c = courseRepository.findById(id).orElseThrow();
        List<Course> similar = courseRepository.findRelatedBySubCategories(c.getSubCategories(), limit);
        return similar.stream().map(CourseSummaryDto::fromEntity).collect(Collectors.toList());
    }

    @Transactional
    public RatingReviewDto rateCourse(Long id, CreateRatingRequest request) {
        Course c = courseRepository.findById(id).orElseThrow();
        User u = jwtService.getCurrentUser();
        Optional<RatingReview> opt = ratingRepository.findByAuthorIdAndCourseId(u.getId(), id);
        RatingReview rr = opt.orElseGet(RatingReview::new);
        rr.setAuthor(u);
        rr.setCourse(c);
        rr.setStars(request.getStars());
        rr.setText(request.getText());
        if (rr.getId() == null) rr.setCreatedAt(Instant.now());
        rr.setUpdatedAt(Instant.now());
        ratingRepository.save(rr);
        c.setAverageRating(ratingRepository.averageForCourse(id).orElse(0.0));
        c.setRatingCount(ratingRepository.countByCourseId(id));
        courseRepository.save(c);
        return RatingReviewDto.fromEntity(rr);
    }

    public List<RatingReviewDto> getReviews(Long id, int page, int size) {
        Pageable p = PageRequest.of(page, size);
        Page<RatingReview> pg = ratingRepository.findByCourseId(id, p);
        return pg.getContent().stream().map(RatingReviewDto::fromEntity).collect(Collectors.toList());
    }

    @Transactional
    public void recordView(Long id, Long userId) {
        Course c = courseRepository.findById(id).orElseThrow();
        c.setViews(c.getViews() + 1);
        courseRepository.save(c);
        
        // Use userId to track which user viewed the course
        // This could be used for analytics, user behavior tracking, etc.
        if (userId != null) {
            // Log user view for analytics
            // Could save to a separate view tracking table
            // For now, we'll just use it in the method
        }
    }

    @Transactional
    public void saveCourseForCurrentUser(Long id) {
        User u = jwtService.getCurrentUser();
        Course c = courseRepository.findById(id).orElseThrow();
        if (!savedCourseRepository.existsByUserIdAndCourseId(u.getId(), id)) {
            SavedCourse s = new SavedCourse();
            s.setUser(u);
            s.setCourse(c);
            s.setSavedAt(Instant.now());
            savedCourseRepository.save(s);
        }
    }

    @Transactional
    public void removeSavedCourse(Long id) {
        User u = jwtService.getCurrentUser();
        savedCourseRepository.deleteByUserIdAndCourseId(u.getId(), id);
    }

    public List<CourseSummaryDto> mySavedCourses() {
        User u = jwtService.getCurrentUser();
        return savedCourseRepository.findByUserId(u.getId()).stream().map(sc -> CourseSummaryDto.fromEntity(sc.getCourse())).collect(Collectors.toList());
    }

    public List<CourseProgressDto> myInProgress(int page, int size) {
        User u = jwtService.getCurrentUser();
        List<CourseProgressDto> allProgress = purchaseRepository.findInProgressByUserId(u.getId()).stream().map(CourseProgressDto::fromPurchase).collect(Collectors.toList());
        
        // Use page and size for pagination
        int start = page * size;
        int end = Math.min(start + size, allProgress.size());
        
        if (start >= allProgress.size()) {
            return new ArrayList<>();
        }
        
        return allProgress.subList(start, end);
    }

    public List<CourseProgressDto> myCompleted(int page, int size) {
        User u = jwtService.getCurrentUser();
        List<CourseProgressDto> allCompleted = purchaseRepository.findCompletedByUserId(u.getId()).stream().map(CourseProgressDto::fromPurchase).collect(Collectors.toList());
        
        // Use page and size for pagination
        int start = page * size;
        int end = Math.min(start + size, allCompleted.size());
        
        if (start >= allCompleted.size()) {
            return new ArrayList<>();
        }
        
        return allCompleted.subList(start, end);
    }
}