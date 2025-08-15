package org.openmrs.module.etl.api.db.hibernate;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.openmrs.module.etl.VitalsFlattened;
import org.openmrs.module.etl.api.db.VitalsETLDao;

import java.util.Date;

@RequiredArgsConstructor
public class VitalsETLDaoImpl implements VitalsETLDao {

    @Setter
    private SessionFactory sessionFactory;

    @Override
    public VitalsFlattened saveVitals(VitalsFlattened vf) {
        sessionFactory.getCurrentSession().saveOrUpdate(vf);
        return vf;
    }

    @Override
    public void upsertEncounterVital(Integer encounterId, Integer personId, Date obsDate,
                                     String vitalCol, Double value) {
        Session s = sessionFactory.getCurrentSession();

        VitalsFlattened row = s.get(VitalsFlattened.class, encounterId);
        if (row == null) {
            row = new VitalsFlattened();
            row.setEncounterId(encounterId);
            row.setPersonId(personId);
            row.setDate(obsDate);
            applyVital(row, vitalCol, value);
            s.save(row);
        } else {
            // only touch the one column
            applyVital(row, vitalCol, value);
            // row is persistent; Hibernate will dirty-check and flush
        }
    }

    private static void applyVital(VitalsFlattened vf, String col, Double val) {
        if (val == null) return;
        switch (col) {
            case "Systolic blood pressure": vf.setSystolicBloodPressure(val); break;
            case "Diastolic blood pressure": vf.setDiastolicBloodPressure(val); break;
            case "Temperature": vf.setTemperature(val); break;
            case "Height (cm)": vf.setHeightCm(val); break;
            case "Weight (cm)": vf.setWeightCm(val); break;
            case "Pulse": vf.setPulse(val); break;
            case "MUAC": vf.setMuac(val); break;
            case "Respiratory rate": vf.setRespiratoryRate(val); break;
            case "SpO2": vf.setSpo2(val); break;
            default: /* ignore unknown */
        }
    }
}
