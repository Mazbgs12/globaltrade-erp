package com.globaltrade.lc_service.repository;

import com.globaltrade.lc_service.entity.Korporat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KorporatRepository extends JpaRepository<Korporat, String> {
}
