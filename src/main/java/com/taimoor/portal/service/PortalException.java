package com.taimoor.portal.service;

/** A business-rule violation: duplicate enrolment, credit-hour limit, timetable clash, etc. */
public class PortalException extends RuntimeException {
    public PortalException(String message) {
        super(message);
    }
}
