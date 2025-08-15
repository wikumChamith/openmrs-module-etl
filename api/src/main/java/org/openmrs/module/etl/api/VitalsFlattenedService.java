package org.openmrs.module.etl.api;

import org.openmrs.module.etl.VitalsFlattened;

import java.util.Date;

public interface VitalsFlattenedService {

    VitalsFlattened save(VitalsFlattened vitalsFlattened);

    void upsertEncounterVital(Integer encounterId, Integer personId, Date obsDate,
                              String vitalCol, Double value);

}
