package com.eventstorming.export.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataExportRepository extends JpaRepository<ExportEntity, String> {
}
