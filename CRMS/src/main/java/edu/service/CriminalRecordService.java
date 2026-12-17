package edu.service;

import edu.model.CriminalRecord;
import edu.repository.CriminalRecordRepository;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class CriminalRecordService {

    private final CriminalRecordRepository repository;

    public CriminalRecordService() {
        this.repository = new CriminalRecordRepository();
    }

    public CriminalRecord addRecord(CriminalRecord record) {
        repository.save(record);
        return record;
    }

    public List<CriminalRecord> getAllRecords() {
        return repository.findAll();
    }

    public Optional<CriminalRecord> findRecordByAppId(String recordId) {
        return repository.findByRecordId(recordId);
    }

    public Optional<CriminalRecord> findRecordByObjectId(ObjectId id) {
        return repository.findById(id);
    }

    public void updateRecord(ObjectId id, Bson updates) {
        repository.update(id, updates);
    }

    public void deleteRecord(ObjectId id) {
        repository.deleteById(id);
    }

    public void deleteRecordByAppId(String recordId) {
        repository.findByRecordId(recordId).ifPresent(record ->
                repository.deleteById(record.getId()));
    }
}