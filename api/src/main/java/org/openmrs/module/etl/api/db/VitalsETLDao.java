package org.openmrs.module.etl.api.db;

import org.openmrs.module.etl.VitalsFlattened;

import java.util.Date;

public interface VitalsETLDao {

    VitalsFlattened saveVitals(VitalsFlattened vf);

    void upsertEncounterVital(Integer encounterId, Integer personId, Date obsDate,
                         String vitalCol, Double value);

}
