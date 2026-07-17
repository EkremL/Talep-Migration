package com.talep.data.migration.talep.newdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "T_KADRO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonnelKadroMigrationEntity {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "ADI")
    private String adi;
}
