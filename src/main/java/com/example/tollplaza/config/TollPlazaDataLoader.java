package com.example.tollplaza.config;

import com.example.tollplaza.model.TollPlaza;
import com.example.tollplaza.repository.TollPlazaRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TollPlazaDataLoader {

    private final TollPlazaRepository repository;

    @PostConstruct
    public void loadCsv() {
        ClassPathResource resource = new ClassPathResource("toll_plazas.csv");
        if (!resource.exists()) {
            log.warn("toll_plazas.csv not found on classpath. Application will run with an empty toll repository.");
            return;
        }

        List<TollPlaza> toSave = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) {
                    first = false; // skip header
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 3) {
                    continue;
                }
                String name = parts[0].trim();
                String latStr = parts[1].trim();
                String lonStr = parts[2].trim();
                if (name.isEmpty() || latStr.isEmpty() || lonStr.isEmpty()) {
                    continue;
                }
                try {
                    double lat = Double.parseDouble(latStr);
                    double lon = Double.parseDouble(lonStr);
                    TollPlaza plaza = new TollPlaza();
                    plaza.setName(name);
                    plaza.setLatitude(lat);
                    plaza.setLongitude(lon);
                    toSave.add(plaza);
                } catch (NumberFormatException ex) {
                    log.warn("Skipping invalid row in toll_plazas.csv: {}", line);
                }
            }
        } catch (IOException e) {
            log.error("Failed to read toll_plazas.csv", e);
            return;
        }

        if (!toSave.isEmpty()) {
            repository.saveAll(toSave);
            log.info("Loaded {} toll plazas from CSV (upsert via JPA)", toSave.size());
        } else {
            log.warn("No toll plazas loaded from CSV.");
        }
    }
}

