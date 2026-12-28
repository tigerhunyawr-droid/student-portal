package com.taimoor.portal.controller;

import com.taimoor.portal.dto.AttendanceSummaryResponse;
import com.taimoor.portal.service.AdminService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private final AdminService admin;

    public AdminController(AdminService admin) { this.admin = admin; }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return admin.dashboard();
    }

    @GetMapping("/low-attendance")
    public List<AttendanceSummaryResponse> lowAttendance() {
        return admin.lowAttendanceStudents();
    }
}
