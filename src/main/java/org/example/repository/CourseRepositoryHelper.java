package org.example.repository;

import org.example.entity.PayoutRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepositoryHelper extends JpaRepository<PayoutRequest, Long> { }
