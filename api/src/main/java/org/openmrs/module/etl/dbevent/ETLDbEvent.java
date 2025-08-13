package org.openmrs.module.etl.dbevent;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.openmrs.module.dbevent.DbEvent;
import org.openmrs.module.dbevent.DbEventListener;
import org.openmrs.module.dbevent.Operation;
import org.openmrs.module.etl.VitalsFlattened;
import org.openmrs.module.etl.api.VitalsFlattenedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.transaction.Transactional;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Date;
import java.util.Map;

@AllArgsConstructor
public class ETLDbEvent extends DbEventListener {

    private static final Logger log = LoggerFactory.getLogger(ETLDbEvent.class);

    private final VitalsFlattenedService vitalsFlattenedService;


    // concept_id -> target column name in the flattened table
    private static final Map<Integer, String> VITALS_MAP = Map.of(
            2017, "Systolic blood pressure",
            2018, "Diastolic blood pressure",
            2019, "Temperature",
            2020, "Height (cm)",
            2021, "Weight (cm)",
            2022, "Pulse",
            2023, "MUAC",
            2024, "Respiratory rate",
            2026, "SpO2"
    );

    @Override
    @Transactional
    public void processEvent(DbEvent dbEvent) {
        Map<String, Object> after = dbEvent.getAfter();
        if (after == null) return;

        // Only INSERT or UPDATE
        if (!(dbEvent.getOperation() == Operation.INSERT || dbEvent.getOperation() == Operation.UPDATE)) {
            return;
        }

        Integer obsId    = asInt(after.get("obs_id"));
        Integer personId = asInt(after.get("person_id"));
        Integer conceptId = asInt(after.get("concept_id"));
        // Source column is obs_datetime in obs; we will store into obs_date_time in flattened
        Object srcObsDt = after.get("obs_datetime");
        Date obsDate = toDate(srcObsDt);

        if (obsId == null || personId == null || conceptId == null || obsDate == null) {
            log.debug("Skip row. Missing required keys obsId/personId/conceptId/obsDate. after={}", after);
            return;
        }

        String vitalCol = VITALS_MAP.get(conceptId);
        if (vitalCol == null) {
            // Not a vital we care about
            return;
        }

        Double vitalValue = coerceToDouble(extractValue(after));
        if (vitalValue == null) {
            // Only store numeric vitals here
            log.debug("Non-numeric or null vital value. after={}", after);
            return;
        }

        // Upsert by obsId
        VitalsFlattened vf = new VitalsFlattened();
        vf.setObsId(obsId);
        vf.setPersonId(personId);
        vf.setDate(obsDate);

        applyVital(vf, vitalCol, vitalValue);

        vitalsFlattenedService.save(vf);
    }

    private static Object extractValue(Map<String, Object> after) {
        if (after.get("value_numeric") != null) return after.get("value_numeric");
        if (after.get("value_text") != null) return after.get("value_text");     // ignored if non-numeric
        if (after.get("value_coded") != null) return after.get("value_coded");   // ignored if non-numeric
        if (after.get("value_datetime") != null) return after.get("value_datetime");
        if (after.get("value_complex") != null) return after.get("value_complex");
        return null;
    }


    private static Date toDate(Object o) {
        if (o == null) return null;

        if (o instanceof Date) {
            return (Date) o;
        }
        if (o instanceof Long) {
            return new Date((Long) o);
        }
        if (o instanceof Integer) {
            return new Date(((Integer) o).longValue());
        }
        if (o instanceof CharSequence) {
            String s = o.toString().trim();

            // epoch millis in a string
            if (s.matches("^-?\\d+$")) {
                try { return new Date(Long.parseLong(s)); } catch (NumberFormatException ignore) {}
            }

            // ISO-8601 with Z or offset
            try { return Date.from(Instant.parse(s)); } catch (Exception ignore) {}
            try {
                return Date.from(OffsetDateTime.parse(s, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toInstant());
            } catch (Exception ignore) {}

            // ISO local date time (no zone)
            try {
                LocalDateTime ldt = LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
            } catch (Exception ignore) {}

            // Fallback: "yyyy-MM-dd HH:mm[:ss][.SSS]"
            DateTimeFormatter f = new DateTimeFormatterBuilder()
                    .appendPattern("yyyy-MM-dd HH:mm")
                    .optionalStart().appendPattern(":ss").optionalEnd()
                    .optionalStart().appendPattern(".SSS").optionalEnd()
                    .toFormatter();
            try {
                LocalDateTime ldt = LocalDateTime.parse(s, f);
                return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
            } catch (Exception ignore) {}
        }
        return null;
    }

    private static Integer asInt(Object o) {
        if (o instanceof Integer) return (Integer) o;
        if (o instanceof Long) return ((Long) o).intValue();
        if (o instanceof Number) return ((Number) o).intValue();
        if (o instanceof CharSequence) {
            try { return Integer.valueOf(o.toString()); } catch (Exception ignore) {}
        }
        return null;
    }

    private static Double coerceToDouble(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).doubleValue();
        if (v instanceof CharSequence) {
            try { return Double.valueOf(v.toString()); } catch (Exception ignore) {}
        }
        return null;
    }

    private static void applyVital(VitalsFlattened vf, String col, Double val) {
        switch (col) {
            case "Systolic blood pressure":
                vf.setSystolicBloodPressure(val);
                break;
            case "Diastolic blood pressure":
                vf.setDiastolicBloodPressure(val);
                break;
            case "Temperature":
                vf.setTemperature(val);
                break;
            case "Height (cm)":
                vf.setHeightCm(val);
                break;
            case "Weight (cm)":
                vf.setWeightCm(val);
                break;
            case "Pulse":
                vf.setPulse(val);
                break;
            case "MUAC":
                vf.setMuac(val);
                break;
            case "Respiratory rate":
                vf.setRespiratoryRate(val);
                break;
            case "SpO2":
                vf.setSpo2(val);
                break;
        }
    }
}
