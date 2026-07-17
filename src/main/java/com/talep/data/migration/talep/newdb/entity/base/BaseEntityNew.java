package com.talep.data.migration.talep.newdb.entity.base;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntityNew {

    @Column(name = "AKTIF_MI")
    private Boolean aktifMi;

    @Column(name = "EKLEYEN_KULLANICI")
    private String ekleyenKullanici;

    @Column(name = "GUNCELLEYEN_KULLANICI")
    private String guncelleyenKullanici;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;
}
