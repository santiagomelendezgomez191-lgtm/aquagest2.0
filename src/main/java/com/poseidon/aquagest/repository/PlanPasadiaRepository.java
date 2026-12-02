package com.poseidon.aquagest.repository;

import com.poseidon.aquagest.model.PlanPasadia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlanPasadiaRepository extends JpaRepository<PlanPasadia, Long> {
    List<PlanPasadia> findByActivoTrue();
}
