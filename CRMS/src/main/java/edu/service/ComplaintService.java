package edu.service;

import edu.model.Complaint;
import edu.repository.ComplaintRepository;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class ComplaintService {

    private final ComplaintRepository repository;

    public ComplaintService() {
        this.repository = new ComplaintRepository();
    }

    public void addComplaint(Complaint complaint) {
        repository.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return repository.findAll();
    }

    public Optional<Complaint> getComplaintById(ObjectId id) {
        return repository.findById(id);
    }

    public List<Complaint> getComplaintsByReporter(String reportedBy) {
        return repository.findByField("reportedBy", reportedBy);
    }

    public void updateComplaint(ObjectId id, Bson updates) {
        repository.update(id, updates);
    }

    public void deleteComplaint(ObjectId id) {
        repository.deleteById(id);
    }
}