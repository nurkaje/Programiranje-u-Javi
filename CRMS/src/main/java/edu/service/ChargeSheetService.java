package edu.service;

import edu.model.ChargeSheet;
import edu.repository.ChargeSheetRepository;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class ChargeSheetService {

    private final ChargeSheetRepository repository;

    public ChargeSheetService() {
        this.repository = new ChargeSheetRepository();
    }

    public void addChargeSheet(ChargeSheet chargeSheet) {
        repository.save(chargeSheet);
    }

    public List<ChargeSheet> getAllChargeSheets() {
        return repository.findAll();
    }

    public Optional<ChargeSheet> getChargeSheetByObjectId(ObjectId id) {
        return repository.findById(id);
    }

    public Optional<ChargeSheet> getChargeSheetByCaseNumber(String caseNumber) {
        return repository.findByCaseNumber(caseNumber);
    }

    public List<ChargeSheet> getChargeSheetsByCriminalRecordId(ObjectId criminalRecordId) {
        return repository.findByField("criminalRecordId", criminalRecordId);
    }

    public void updateChargeSheet(ObjectId id, Bson updates) {
        repository.update(id, updates);
    }

    public void deleteChargeSheet(ObjectId id) {
        repository.deleteById(id);
    }

    public void deleteChargeSheetByCaseNumber(String caseNumber) {
        repository.findByCaseNumber(caseNumber).ifPresent(chargeSheet ->
                repository.deleteById(chargeSheet.getId()));
    }
}