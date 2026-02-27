package com.example.demo.repository;

import com.example.demo.entity.BinTelemetry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BinTelemetryRepository extends JpaRepository<BinTelemetry, Long> {
}