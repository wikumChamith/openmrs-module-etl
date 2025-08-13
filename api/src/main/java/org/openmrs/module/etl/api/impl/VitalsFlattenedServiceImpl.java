package org.openmrs.module.etl.api.impl;

import lombok.Setter;
import org.openmrs.api.impl.BaseOpenmrsService;
import org.openmrs.module.etl.VitalsFlattened;
import org.openmrs.module.etl.api.VitalsFlattenedService;
import org.openmrs.module.etl.api.db.VitalsETLDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Setter
@Service
@Transactional
public class VitalsFlattenedServiceImpl extends BaseOpenmrsService implements VitalsFlattenedService {

    private VitalsETLDao vitalsETLDao;

    @Override
     public VitalsFlattened save(VitalsFlattened vitalsFlattened) {
        return vitalsETLDao.saveVitals(vitalsFlattened);
    }

}
