package com.pharmacy.cache.config;

import com.pharmacy.cache.entity.Medicine;
import com.pharmacy.cache.repository.MedicineRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MedicineRepository medicineRepository;

    public DataInitializer(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @Override
    public void run(String... args) {
        if (medicineRepository.count() == 0) {
            medicineRepository.saveAll(List.of(
                    new Medicine(null, "Panadol Extra", "Giảm đau, hạ sốt", "GSK", new BigDecimal("25000"), 500),
                    new Medicine(null, "Augmentin 625mg", "Kháng sinh phổ rộng", "GSK", new BigDecimal("145000"), 200),
                    new Medicine(null, "Efferalgan 500mg", "Viên sủi giảm đau hạ sốt", "UPSA", new BigDecimal("48000"), 350),
                    new Medicine(null, "Vitamin C 500mg", "Bổ sung vitamin C tăng đề kháng", "DHG Pharma", new BigDecimal("35000"), 800),
                    new Medicine(null, "Berberin", "Hỗ trợ điều trị rối loạn tiêu hóa", "Traphaco", new BigDecimal("22000"), 600)
            ));
        }
    }
}
