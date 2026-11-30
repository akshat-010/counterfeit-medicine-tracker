package com.meditrack.counterfeit.repository;

import com.meditrack.counterfeit.model.MedicineBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicineBatchRepository extends JpaRepository<MedicineBatch, String> {
}
