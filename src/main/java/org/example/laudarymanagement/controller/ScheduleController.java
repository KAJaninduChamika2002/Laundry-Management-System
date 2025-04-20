package org.example.laudarymanagement.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.laudarymanagement.model.Schedule;
import org.example.laudarymanagement.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin(origins = "*")
public class ScheduleController {

    private final ScheduleService scheduleService;
    public ScheduleController(ScheduleService scheduleService) { this.scheduleService = scheduleService; }

    public record CreateReq(Long orderId, String type, String slotStart, String slotEnd, String staffEmail, String routeNotes) {}
    public record StatusReq(String status, String routeNotes) {}

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateReq req) {
        Schedule.Type type = Schedule.Type.valueOf(req.type().toUpperCase());
        LocalDateTime start = LocalDateTime.parse(req.slotStart());
        LocalDateTime end = LocalDateTime.parse(req.slotEnd());
        Optional<Schedule> s = scheduleService.create(req.orderId(), type, start, end, req.staffEmail(), req.routeNotes());
        return s.<ResponseEntity<?>>map(x -> ResponseEntity.status(HttpStatus.CREATED).body(x))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Time slot conflict for staff")));
    }

    @GetMapping("/staff")
    public List<Schedule> staffTasks(@RequestParam String email) { return scheduleService.tasksForStaff(email); }

    @GetMapping("/staff/deliverable")
    public List<Schedule> staffDeliverable(@RequestParam String email) { return scheduleService.staffDeliverable(email); }

    @GetMapping("/order/{orderId}")
    public List<Schedule> forOrder(@PathVariable Long orderId) { return scheduleService.forOrder(orderId); }

    @GetMapping("/all")
    public List<Schedule> all() { return scheduleService.listAll(); }

    @GetMapping("/deliverable")
    public List<Schedule> deliverable() { return scheduleService.listDeliverable(); }

    @PostMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        Schedule.Status status = Schedule.Status.valueOf(req.status().toUpperCase());
        return scheduleService.updateStatus(id, status, req.routeNotes())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<?> assign(@PathVariable Long id, @RequestParam String email) {
        return scheduleService.assignToStaff(id, email)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}


