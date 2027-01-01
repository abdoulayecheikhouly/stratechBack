package com.stratech.site.repository;

import com.stratech.site.domain.HomeCard;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HomeCardRepository extends JpaRepository<HomeCard, Long> {

    @EntityGraph(attributePaths = "category")
    List<HomeCard> findAllByOrderByPositionAsc();
}
