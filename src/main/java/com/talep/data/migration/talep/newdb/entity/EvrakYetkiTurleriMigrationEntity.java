package com.talep.data.migration.talep.newdb.entity;

import com.talep.data.migration.talep.newdb.entity.base.BaseEntityNew;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "EVRAK_YETKI_TURLERI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvrakYetkiTurleriMigrationEntity extends BaseEntityNew {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "YETKI_ISMI")
    private String yetkiIsmi;
}
