package org.openmrs.module.etl.api.db.hibernate;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.openmrs.module.etl.Vital;
import org.openmrs.module.etl.VitalsFlattened;
import org.openmrs.module.etl.api.db.VitalsETLDao;

import java.util.Date;

@Setter
@RequiredArgsConstructor
public class VitalsETLDaoImpl implements VitalsETLDao {

    private SessionFactory sessionFactory;

    @Override
    public VitalsFlattened saveVitals(VitalsFlattened vf) {
        sessionFactory.getCurrentSession().saveOrUpdate(vf);
        return vf;
    }

    @Override
    public VitalsFlattened findByEncounterId(Integer encounterId) {
        return sessionFactory.getCurrentSession().get(VitalsFlattened.class, encounterId);
    }

}
