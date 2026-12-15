package service;

import dao.CustomerDAO;
import exception.AppException;
import exception.DatabaseException;
import exception.ValidationException;
import java.util.List;
import model.Customer;

/**
 * Layanan bisnis untuk menampilkan, mencari, memfilter (method overloading),
 * dan memperbarui data nasabah.
 */
public class CustomerService {

    private CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    public CustomerService(CustomerDAO customerDAO) {
        this.customerDAO = (customerDAO != null) ? customerDAO : new CustomerDAO();
    }

    public List<Customer> getAllCustomers() throws DatabaseException {
        return customerDAO.findAll();
    }

    public Customer findById(String customerId) throws AppException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new ValidationException("Customer ID tidak boleh kosong.");
        }
        return customerDAO.findById(customerId.trim());
    }

    /**
     * Polymorphism (Method Overloading #1): Filter nasabah berdasarkan jenis pekerjaan.
     */
    public List<Customer> filterCustomers(String job) throws DatabaseException {
        if (job == null || job.trim().isEmpty() || "ALL".equalsIgnoreCase(job.trim())) {
            return customerDAO.findAll();
        }
        return customerDAO.findByJob(job.trim());
    }

    /**
     * Polymorphism (Method Overloading #2): Filter nasabah berdasarkan rentang usia.
     */
    public List<Customer> filterCustomers(int minAge, int maxAge) throws AppException {
        if (minAge < 0 || maxAge < 0) {
            throw new ValidationException("Batas usia tidak boleh bernilai negatif.");
        }
        if (minAge > maxAge) {
            throw new ValidationException(
                    "Usia minimum (" + minAge + ") tidak boleh lebih besar dari usia maksimum ("
                    + maxAge + ").");
        }
        return customerDAO.findByAgeRange(minAge, maxAge);
    }

    public void updateCustomer(Customer customer) throws AppException {
        if (customer == null) {
            throw new ValidationException("Data nasabah yang diperbarui tidak boleh null.");
        }
        if (customerDAO.findById(customer.getCustomerId()) == null) {
            throw new ValidationException(
                    "Nasabah dengan ID '" + customer.getCustomerId() + "' tidak ditemukan.");
        }
        customerDAO.update(customer);
    }

    public List<String> getAvailableJobs() throws DatabaseException {
        return customerDAO.findDistinctJobs();
    }
}
