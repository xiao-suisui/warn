package com.warn.backend.repository;

import com.warn.backend.entity.WarningRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarningRecordRepository extends JpaRepository<WarningRecord, Long> {

	List<WarningRecord> findAllByOrderByOccurredAtDescIdDesc();

	List<WarningRecord> findAllByDataTypeOrderByOccurredAtDescIdDesc(String dataType);
}
