package com.Restoran.backend.Controller;

import com.Restoran.backend.Model.DashboardRingkasan;
import com.Restoran.backend.Service.DashboardService;

import java.sql.SQLException;

public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        if (service == null) {
            throw new IllegalArgumentException("Service tidak boleh null.");
        }
        this.service = service;
    }

    public DashboardRingkasan muat() throws SQLException {
        return service.muat();
    }
}
