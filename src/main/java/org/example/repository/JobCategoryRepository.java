package org.example.repository;

import io.micrometer.common.lang.NonNull;
import org.example.entity.JobCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobCategoryRepository extends JpaRepository<JobCategory, Long> {

    @Query("SELECT jc FROM JobCategory jc ORDER BY jc.name")
    List<JobCategory> findAllTopLevel();

    @NonNull
    List<JobCategory> findAllById(@NonNull Iterable<Long> ids);
}
