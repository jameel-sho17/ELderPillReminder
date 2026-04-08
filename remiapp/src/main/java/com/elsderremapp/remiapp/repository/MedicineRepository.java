package com.elsderremapp.remiapp.repository;

import com.elsderremapp.remiapp.model.Medicine;
import com.elsderremapp.remiapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface MedicineRepository extends JpaRepository<Medicine,Long> {
    List<Medicine> findByUserId(Long userId);
    Optional<Medicine> findByIdAndUserId(Long id, Long userId);
    List<Medicine> findByTimeAndConfirmedTrue(LocalTime time);
}
