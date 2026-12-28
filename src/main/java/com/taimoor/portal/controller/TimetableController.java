package com.taimoor.portal.controller;

import com.taimoor.portal.dto.TimetableSlotRequest;
import com.taimoor.portal.dto.TimetableSlotResponse;
import com.taimoor.portal.service.TimetableService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/timetable")
public class TimetableController {
    private final TimetableService timetable;

    public TimetableController(TimetableService timetable) { this.timetable = timetable; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TimetableSlotResponse addSlot(@Valid @RequestBody TimetableSlotRequest request) {
        return TimetableSlotResponse.from(timetable.addSlot(request));
    }

    @GetMapping
    public List<TimetableSlotResponse> weekly(@RequestParam int semester) {
        return timetable.weeklySchedule(semester).stream().map(TimetableSlotResponse::from).toList();
    }

    @GetMapping("/students/{studentId}")
    public List<TimetableSlotResponse> forStudent(@PathVariable long studentId,
                                                  @RequestParam int semester) {
        return timetable.scheduleForStudent(studentId, semester).stream()
                .map(TimetableSlotResponse::from).toList();
    }

    @GetMapping("/students/{studentId}/conflicts")
    public List<String> conflicts(@PathVariable long studentId, @RequestParam int semester) {
        return timetable.conflictsForStudent(studentId, semester);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        timetable.deleteSlot(id);
    }
}
