package com.taimoor.portal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "portal")
public class PortalProperties {
    private String apiKey = "portal-local-2026";
    private int maxCreditHoursPerSemester = 18;
    private double lowAttendanceThreshold = 75.0;

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public int getMaxCreditHoursPerSemester() { return maxCreditHoursPerSemester; }
    public void setMaxCreditHoursPerSemester(int maxCreditHoursPerSemester) {
        this.maxCreditHoursPerSemester = maxCreditHoursPerSemester;
    }
    public double getLowAttendanceThreshold() { return lowAttendanceThreshold; }
    public void setLowAttendanceThreshold(double lowAttendanceThreshold) {
        this.lowAttendanceThreshold = lowAttendanceThreshold;
    }
}
