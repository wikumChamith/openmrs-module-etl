package org.openmrs.module.etl.api;

import org.openmrs.module.etl.VitalsFlattened;

import java.util.Map;

public interface VitalsFlattenedService {

    VitalsFlattened save(VitalsFlattened vitalsFlattened);

    void processObsChange(Map<String, Object> after);

}
