package com.talep.data.migration.talep.newdb.entity;

import java.time.LocalDateTime;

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
@Table(name = "TUTANAK_FORMU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TutanakFormuMigrationEntity extends BaseEntityNew {

    @Id
    @Column(name = "TUTANAK_ID")
    private Long tutanakId;

    @Column(name = "ISLEM_TARIHI")
    private LocalDateTime islemTarihi;

    @Column(name = "KADRO_ID")
    private Long kadroId;

    @Column(name = "TUTANAK_BIRIM")
    private Long tutanakBirimId;

    @Column(name = "TUTANAK_BURO")
    private String tutanakBuro;

    @Column(name = "TUTANAK_DIZIN")
    private String tutanakDizin;

    @Column(name = "TUTANAK_CINS")
    private String tutanakCins;

    @Column(name = "TUTANAK_YIL")
    private String tutanakYil;

    @Column(name = "TUTANAK_SAHIP")
    private Long tutanakSahipId;

    @Column(name = "IMHA_EDILMIS_EVRAK_SAYISI")
    private Integer imhaEdilmisEvrakSayisi;
}
