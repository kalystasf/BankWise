package service;

import exception.AppException;
import java.util.List;
import model.Customer;
import model.PredictionRecord;

/**
 * Kontrak layanan prediksi minat nasabah terhadap deposito berjangka.
 * Direalisasikan secara polimorfik oleh RuleBasedPredictionService dan MLPredictionService.
 */
public interface PredictionService {

    PredictionRecord predict(Customer customer) throws AppException;

    List<PredictionRecord> predictAll(List<Customer> customers) throws AppException;

    String getModelName();
}
