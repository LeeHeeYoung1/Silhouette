package com.app.silhouette.attendance;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/weekly")
    public ResponseEntity<AttendanceDTO> getWeeklyAttendance(@RequestAttribute("id") String loginId) {
        return ResponseEntity.ok(attendanceService.getWeeklyStatus(loginId));
    }

    @PostMapping("/check")
    public ResponseEntity<?> checkInToday(@RequestAttribute("id") String loginId) {
        try {
            return ResponseEntity.ok(attendanceService.checkInToday(loginId));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}