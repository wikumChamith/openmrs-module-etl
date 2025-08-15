package org.openmrs.module.etl.api.db;

import org.openmrs.module.etl.Vital;
import org.openmrs.module.etl.VitalsFlattened;

import java.util.Date;

public interface VitalsETLDao {

    VitalsFlattened saveVitals(VitalsFlattened vf);

    VitalsFlattened findByEncounterId(Integer encounterId);

}
