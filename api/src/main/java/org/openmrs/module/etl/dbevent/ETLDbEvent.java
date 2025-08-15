package org.openmrs.module.etl.dbevent;

import lombok.AllArgsConstructor;
import org.openmrs.module.dbevent.DbEvent;
import org.openmrs.module.dbevent.DbEventListener;
import org.openmrs.module.dbevent.Operation;
import org.openmrs.module.etl.api.VitalsFlattenedService;

import javax.transaction.Transactional;

@AllArgsConstructor
public class ETLDbEvent extends DbEventListener {


    private final VitalsFlattenedService vitalsFlattenedService;

    @Override
    @Transactional
    public void processEvent(DbEvent dbEvent) {
        if(!(dbEvent.getOperation() == Operation.INSERT || dbEvent.getOperation() == Operation.UPDATE)) {
            return;
        }
        vitalsFlattenedService.processObsChange(dbEvent.getAfter());
    }


}
