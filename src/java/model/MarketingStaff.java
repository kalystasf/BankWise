package model;

import exception.ValidationException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Representasi pengguna dengan peran Marketing Staff.
 * Memiliki atribut tambahan divisi serta method pembuatan kampanye pemasaran.
 */
public class MarketingStaff extends User {

    public static final String ROLE_MARKETING_STAFF = "MARKETING_STAFF";

    private static final List<String> ALLOWED_FEATURES = Collections.unmodifiableList(
            Arrays.asList(
                    FEATURE_LOGIN,
                    FEATURE_VIEW_CUSTOMERS,
                    FEATURE_CREATE_CAMPAIGN,
                    FEATURE_SELECT_TARGETS,
                    FEATURE_PREDICT_INTEREST,
                    FEATURE_SELECT_MODEL,
                    FEATURE_SEGMENT_CUSTOMERS,
                    FEATURE_RECORD_OUTCOME,
                    FEATURE_VIEW_REPORTS
            )
    );

    private String divisi;

    public MarketingStaff(String userId, String username, String password,
            String namaLengkap, String divisi) throws ValidationException {
        super(userId, username, password, namaLengkap);
        setDivisi(divisi);
    }

    @Override
    public String getRole() {
        return ROLE_MARKETING_STAFF;
    }

    @Override
    public List<String> getAllowedFeatures() {
        return ALLOWED_FEATURES;
    }

    public Campaign buatCampaign(String namaCampaign) throws ValidationException {
        String generatedId = "CMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Campaign(generatedId, namaCampaign, this);
    }

    public String getDivisi() {
        return divisi;
    }

    public final void setDivisi(String divisi) throws ValidationException {
        if (divisi == null || divisi.trim().isEmpty()) {
            throw new ValidationException("Divisi staf pemasaran tidak boleh kosong.");
        }
        this.divisi = divisi.trim();
    }
}
