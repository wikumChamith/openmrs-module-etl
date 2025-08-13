package org.openmrs.module.etl.api.db.hibernate;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.hibernate.SessionFactory;
import org.openmrs.module.etl.VitalsFlattened;
import org.openmrs.module.etl.api.db.VitalsETLDao;

@RequiredArgsConstructor
public class VitalsETLDaoImpl implements VitalsETLDao {

    @Setter
    private SessionFactory sessionFactory;

    @Override
    public VitalsFlattened saveVitals(VitalsFlattened vf) {
        sessionFactory.getCurrentSession().saveOrUpdate(vf);
        return vf;
    }
}
