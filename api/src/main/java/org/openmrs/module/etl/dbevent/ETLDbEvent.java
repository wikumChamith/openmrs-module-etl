package org.openmrs.module.etl.dbevent;

import lombok.AllArgsConstructor;
import org.openmrs.module.dbevent.DbEvent;
import org.openmrs.module.dbevent.DbEventListener;
import org.openmrs.module.dbevent.Operation;
import org.openmrs.module.etl.api.VitalsFlattenedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

    @Override
    @Transactional
    public void processEvent(DbEvent dbEvent) {
        if(!(dbEvent.getOperation() == Operation.INSERT || dbEvent.getOperation() == Operation.UPDATE)) {
            return;
        }
        vitalsFlattenedService.processObsChange(dbEvent.getAfter());
    }


}
