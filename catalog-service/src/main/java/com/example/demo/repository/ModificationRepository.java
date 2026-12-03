package com.example.demo.repository;

import com.example.demo.entity.Modification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModificationRepository extends JpaRepository<Modification, Long> {
    java.util.List<Modification> findAllByGame_Id(Long gameId);
    java.util.Optional<Modification> findFirstByGame_IdAndNameIgnoreCase(Long gameId, String name);
}
