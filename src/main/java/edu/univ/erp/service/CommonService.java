package edu.univ.erp.service;

import edu.univ.erp.data.ErpDAO;

import java.time.Year;

/**
 * Shared service helpers for UI defaults.
 */
public final class CommonService {
    private CommonService() {
    }

    public static int getDefaultAcademicYear() {
        Integer latest = ErpDAO.getLatestSectionYear();
        if (latest != null) {
            return latest;
        }
        return Year.now().getValue();
    }
}


