package com.Restoran.backend.Service;

import com.Restoran.backend.Model.DashboardRingkasan;
import com.Restoran.backend.Repository.DashboardRepository;

import java.sql.SQLException;

/**
 * Sumber data dashboard.
 *
 * <p>Hanya membaca; seluruh perhitungan dilakukan oleh query agregat di
 * {@link DashboardRepository}.
 */
public class DashboardService {

    private final DashboardRepository repository;

    public DashboardService(DashboardRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository tidak boleh null.");
        }
        this.repository = repository;
    }

    public DashboardRingkasan muat() throws SQLException {
        return repository.muat();
    }
}
