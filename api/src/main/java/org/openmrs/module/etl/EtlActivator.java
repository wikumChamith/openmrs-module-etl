/**
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.etl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openmrs.api.context.Context;
import org.openmrs.module.BaseModuleActivator;
import org.openmrs.module.DaemonToken;
import org.openmrs.module.DaemonTokenAware;
import org.openmrs.module.dbevent.DbEventListenerConfig;
import org.openmrs.module.etl.api.VitalsFlattenedService;
import org.openmrs.module.etl.dbevent.ETLDbEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * This class contains the logic that is run every time this module is either started or shutdown
 */
public class EtlActivator extends BaseModuleActivator {


	private final Log log = LogFactory.getLog(this.getClass());

	/**
	 * @see #started()
	 */
	public void started() {
		log.info("Started Etl");
		String sourceName = "PatientChangeSource";
		DbEventListenerConfig listenerConfig = new DbEventListenerConfig(100002, sourceName);
		listenerConfig.setDebeziumProperty("snapshot.mode", "schema_only");
		Set<String> tables = new HashSet<>();
		tables.add("obs");
		listenerConfig.configureTablesToInclude(tables);
		ETLDbEvent listener = new ETLDbEvent(Context.getService(VitalsFlattenedService.class));
		listener.init(listenerConfig);
	}
	
	/**
	 * @see #shutdown()
	 */
	public void shutdown() {
		log.info("Shutdown Etl");
	}

}
