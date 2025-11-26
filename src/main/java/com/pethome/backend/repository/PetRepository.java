package com.pethome.backend.repository;

import com.pethome.backend.entity.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PetRepository extends JpaRepository<Pet, String> {

    @Query("SELECT p FROM Pet p WHERE p.user.id = :userId ORDER BY p.name ASC")
    List<Pet> findByUserId(@Param("userId") String userId);

    @Query("SELECT p FROM Pet p WHERE p.id = :petId AND p.user.id = :userId")
    Optional<Pet> findByIdAndUserId(@Param("petId") String petId, @Param("userId") String userId);

    @Query("SELECT p FROM Pet p WHERE p.user.id = :userId AND p.species = :species")
    List<Pet> findByUserIdAndSpecies(@Param("userId") String userId, @Param("species") String species);
}
