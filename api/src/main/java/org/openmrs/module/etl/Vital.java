package org.openmrs.module.etl;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Vital {
    SYSTOLIC(2017),
    DIASTOLIC(2018),
    TEMPERATURE(2019),
    HEIGHT_CM(2020),
    WEIGHT_CM(2021),
    PULSE(2022),
    MUAC(2023),
    RESP_RATE(2024),
    SPO2(2026);

    private final int conceptId;

    public static java.util.Optional<Vital> fromConcept(Integer cid) {
        if (cid == null) return java.util.Optional.empty();
        for (Vital v : values()) if (v.conceptId == cid) return java.util.Optional.of(v);
        return java.util.Optional.empty();
    }
}