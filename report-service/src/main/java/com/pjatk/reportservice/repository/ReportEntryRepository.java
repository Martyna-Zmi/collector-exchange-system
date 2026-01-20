package com.pjatk.reportservice.repository;

import com.pjatk.reportservice.model.ReportEntry;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReportEntryRepository extends MongoRepository<ReportEntry, String> {
}
