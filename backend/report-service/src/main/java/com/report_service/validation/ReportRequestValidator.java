package com.report_service.validation;

import com.report_service.dto.ReportDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ReportRequestValidator implements ConstraintValidator<ValidReportRequest, ReportDTO> {

    @Override
    public boolean isValid(ReportDTO dto, ConstraintValidatorContext context) {

        if (dto == null) return true;

        boolean hasUser = dto.getReportedUserId() != null;
        boolean hasTravel = dto.getTravelContentId() != null;

        // ❌ cannot have both
        if (hasUser && hasTravel) {
            return false;
        }

        // ❌ must have one
        if (!hasUser && !hasTravel) {
            return false;
        }

        // 🔥 type consistency check
        if ("USER".equalsIgnoreCase(dto.getReportType())) {
            return hasUser && !hasTravel;
        }

        if ("TRAVEL".equalsIgnoreCase(dto.getReportType())) {
            return hasTravel && !hasUser;
        }

        return false;
    }
}