package org.openmrs.module.etl.api.db;

import org.openmrs.module.etl.VitalsFlattened;

public interface VitalsETLDao {

    VitalsFlattened saveVitals(VitalsFlattened vf);

}
