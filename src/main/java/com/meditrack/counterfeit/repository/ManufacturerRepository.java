package com.meditrack.counterfeit.repository;

import com.meditrack.counterfeit.model.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository // Marks this interface as a database operations repository component
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {

    /**
     * Looks up a manufacturer inside the database using their unique username/email string.
     * This is used by the login process to verify passwords.
     */
    Optional<Manufacturer> findByUsername(String username);
}
