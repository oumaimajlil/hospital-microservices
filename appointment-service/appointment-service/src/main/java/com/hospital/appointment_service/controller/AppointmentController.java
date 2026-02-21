package com.hospital.appointment_service.controller;

import com.hospital.appointment_service.entity.Appointment;
import com.hospital.appointment_service.repository.AppointmentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentRepository repository;
    private final RestTemplate restTemplate;

    public AppointmentController(AppointmentRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    // ✅ Test endpoint (pour la vidéo)
    @GetMapping("/test")
    public String test() {
        return "Appointment service OK";
    }

    // ✅ GET ALL appointments
    @GetMapping
    public List<Appointment> all() {
        return repository.findAll();
    }

    // ✅ GET appointment by id
    @GetMapping("/{id}")
    public Appointment byId(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
    }

    // ✅ GET appointments by patientId
    @GetMapping("/patient/{patientId}")
    public List<Appointment> byPatient(@PathVariable Long patientId) {
        return repository.findByPatientId(patientId);
    }

    // ✅ POST create appointment (vérifie que le patient existe)
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Appointment appointment) {

        if (appointment.getPatientId() == null) {
            return ResponseEntity.badRequest().body("patientId est obligatoire");
        }

        // Appel direct via Eureka (pas besoin du gateway)
        String url = "http://PATIENT-SERVICE/patients/" + appointment.getPatientId();

        try {
            // On vérifie juste que le patient existe (200 OK attendu)
            restTemplate.getForEntity(url, Void.class);

            Appointment saved = repository.save(appointment);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Patient introuvable ou Patient-Service indisponible");
        }
    }
}