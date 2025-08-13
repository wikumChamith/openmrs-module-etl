package org.openmrs.module.etl;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Table(name = "vitals_flattened_etl")
@Getter
@Setter
public class VitalsFlattened {

    @Id
    @Column(name = "encounter_id")
    private int encounterId;

    @Column(name = "obs_id")
    private int obsId;

    @Column(name = "person_id")
    private int personId;

    @Column(name = "obs_date_time")
    private Date date;

    @Column(name = "systolic_blood_pressure")
    private Double systolicBloodPressure;

    @Column(name = "diastolic_blood_pressure")
    private Double diastolicBloodPressure;

    @Column(name = "temperature")
    private Double temperature;

    @Column(name = "height")
    private Double heightCm;

    @Column(name = "weight")
    private Double weightCm;

    @Column(name = "pulse")
    private Double pulse;

    @Column(name = "MUAC")
    private Double muac;

    @Column(name = "respiratory_rate")
    private Double respiratoryRate;

    @Column(name = "`spO2`")
    private Double spo2;

}
