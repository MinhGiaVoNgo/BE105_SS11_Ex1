package com.pharmacy.cache.controller;

import com.pharmacy.cache.entity.Medicine;
import com.pharmacy.cache.service.MedicineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/medicines")
public class MedicineController {

    private static final Logger log = LoggerFactory.getLogger(MedicineController.class);

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medicine> getMedicineById(@PathVariable Long id) {
        long startNanos = System.nanoTime();
        Medicine medicine = medicineService.getMedicineById(id);
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
        log.info("GET /api/v1/medicines/{} hoàn tất trong {} ms", id, elapsedMs);
        return ResponseEntity.ok()
                .header("X-Response-Time-Ms", String.valueOf(elapsedMs))
                .body(medicine);
    }

    @GetMapping
    public List<Medicine> getAllMedicines() {
        return medicineService.getAllMedicines();
    }

    @PostMapping
    public ResponseEntity<Medicine> createMedicine(@RequestBody Medicine medicine) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicineService.createMedicine(medicine));
    }
}
