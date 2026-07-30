package com.giveflow.repository;

import com.giveflow.entity.Ngo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NgoRepository extends JpaRepository<Ngo, Long> {

    /**
     * Case-insensitive search across name/city/cause — powers the frontend's
     * search box ("search by NGO name or city"). Empty/null search returns all active NGOs.
     */
    @Query("""
           SELECT n FROM Ngo n
           WHERE n.active = true
             AND (:search IS NULL OR :search = ''
                  OR LOWER(n.name) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(n.city) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(n.cause) LIKE LOWER(CONCAT('%', :search, '%')))
           ORDER BY n.name ASC
           """)
    List<Ngo> search(@Param("search") String search);
}
