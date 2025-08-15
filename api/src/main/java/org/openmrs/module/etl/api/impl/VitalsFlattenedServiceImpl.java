package org.openmrs.module.etl.api.impl;

import lombok.Setter;
import org.openmrs.api.impl.BaseOpenmrsService;
import org.openmrs.module.etl.Vital;
import org.openmrs.module.etl.VitalsFlattened;
import org.openmrs.module.etl.api.VitalsFlattenedService;
import org.openmrs.module.etl.api.db.VitalsETLDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;

@Setter
@Service
@Transactional
public class VitalsFlattenedServiceImpl extends BaseOpenmrsService implements VitalsFlattenedService {

    private VitalsETLDao vitalsETLDao;

    @Override
    public VitalsFlattened save(VitalsFlattened vitalsFlattened) {
        return vitalsETLDao.saveVitals(vitalsFlattened);
    }

    public void processObsChange(Map<String, Object> after) {
        Integer encounterId = asInt(after.get("encounter_id"));
        Integer personId = asInt(after.get("person_id"));
        Integer conceptId = asInt(after.get("concept_id"));
        Date obsDate = toDate(after.get("obs_datetime"));

        if (encounterId == null || personId == null || conceptId == null || obsDate == null) {
            throw new IllegalArgumentException("Missing encounter_id/person_id/concept_id/obs_datetime");
        }

        Double vitalValue = coerceToDouble(extractValue(after));
        if (vitalValue == null) {
            throw new IllegalArgumentException("Vital value is null or non-numeric");
        }

        Vital vital = Vital.fromConcept(conceptId)
                .orElseThrow(() -> new IllegalArgumentException("Concept not mapped: " + conceptId));

        VitalsFlattened vf = vitalsETLDao.findByEncounterId(encounterId);
        if (vf == null) {
            vf = new VitalsFlattened();
            vf.setEncounterId(encounterId);
            vf.setPersonId(personId);
            vf.setDate(obsDate);
            applyVital(vf, vital, vitalValue);
        } else {
            vf.setDate(obsDate);
            applyVital(vf, vital, vitalValue);
        }

        vitalsETLDao.saveVitals(vf);
    }

    private static Object extractValue(Map<String, Object> after) {
        if (after.get("value_numeric") != null) return after.get("value_numeric");
        if (after.get("value_text") != null) return after.get("value_text");
        if (after.get("value_coded") != null) return after.get("value_coded");
        if (after.get("value_datetime") != null) return after.get("value_datetime");
        if (after.get("value_complex") != null) return after.get("value_complex");
        return null;
    }

    private static Integer asInt(Object o) {
        if (o instanceof Integer) return (Integer) o;
        if (o instanceof Long) return ((Long) o).intValue();
        if (o instanceof Number) return ((Number) o).intValue();
        if (o instanceof CharSequence) {
            try {
                return Integer.valueOf(o.toString());
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static Double coerceToDouble(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).doubleValue();
        if (v instanceof CharSequence) {
            try {
                return Double.valueOf(v.toString());
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static Date toDate(Object o) {
        if (o == null) return null;
        if (o instanceof Date) return (Date) o;
        if (o instanceof Number) return new Date(((Number) o).longValue());
        if (o instanceof CharSequence) {
            String s = o.toString().trim();
            if (s.matches("^-?\\d+$")) {
                try {
                    return new Date(Long.parseLong(s));
                } catch (NumberFormatException ignored) {
                }
            }
            try {
                return Date.from(java.time.Instant.parse(s));
            } catch (Exception ignored) {
            }
            try {
                return Date.from(java.time.OffsetDateTime.parse(
                        s, java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME).toInstant());
            } catch (Exception ignored) {
            }
            try {
                java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(
                        s, java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return Date.from(ldt.atZone(java.time.ZoneId.systemDefault()).toInstant());
            } catch (Exception ignored) {
            }
            java.time.format.DateTimeFormatter f = new java.time.format.DateTimeFormatterBuilder()
                    .appendPattern("yyyy-MM-dd HH:mm")
                    .optionalStart().appendPattern(":ss").optionalEnd()
                    .optionalStart().appendPattern(".SSS").optionalEnd()
                    .toFormatter();
            try {
                java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(s, f);
                return Date.from(ldt.atZone(java.time.ZoneId.systemDefault()).toInstant());
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static void applyVital(VitalsFlattened vf, Vital vital, Double val) {
        switch (vital) {
            case SYSTOLIC:
                vf.setSystolicBloodPressure(val); break;
            case DIASTOLIC:
                vf.setDiastolicBloodPressure(val); break;
            case TEMPERATURE:
                vf.setTemperature(val); break;
            case HEIGHT_CM:
                vf.setHeightCm(val); break;
            case WEIGHT_CM:
                vf.setWeightCm(val); break;
            case PULSE:
                vf.setPulse(val); break;
            case MUAC:
                vf.setMuac(val); break;
            case RESP_RATE:
                vf.setRespiratoryRate(val); break;
            case SPO2:
                vf.setSpo2(val); break;
        }
    }

}
