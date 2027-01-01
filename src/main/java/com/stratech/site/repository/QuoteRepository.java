package com.stratech.site.repository;

import com.stratech.site.domain.QuoteRequest;
import com.stratech.site.domain.enums.QuoteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuoteRepository extends JpaRepository<QuoteRequest, Long>, JpaSpecificationExecutor<QuoteRequest> {

    @Query(value = "select nextval('quote_number_seq')", nativeQuery = true)
    long nextNumber();

    long countByStatus(QuoteStatus status);

    List<QuoteRequest> findTop5ByOrderByCreatedAtDescIdDesc();
}
