package com.report_service.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ReportRequestValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidReportRequest {

    String message() default "Invalid report request: must provide either reportedUserId or travelContentId based on reportType";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}