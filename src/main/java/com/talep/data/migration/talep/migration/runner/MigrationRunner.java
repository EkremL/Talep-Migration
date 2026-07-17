package com.talep.data.migration.talep.migration.runner;

import com.talep.data.migration.talep.migration.service.AsdTurleriMigrationService;
import com.talep.data.migration.talep.migration.service.BurolarMigrationService;
import com.talep.data.migration.talep.migration.service.CevapFormuMigrationService;
import com.talep.data.migration.talep.migration.service.EvrakYetkiTurleriSeedService;
import com.talep.data.migration.talep.migration.service.IllerMigrationService;
import com.talep.data.migration.talep.migration.service.KadroValidationService;
import com.talep.data.migration.talep.migration.service.OpFormuMigrationService;
import com.talep.data.migration.talep.migration.service.TalepFormuMigrationService;
import com.talep.data.migration.talep.migration.service.TutanakBirimMigrationService;
import com.talep.data.migration.talep.migration.service.TutanakFormuMigrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@EnableConfigurationProperties(MigrationProperties.class)
public class MigrationRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigrationRunner.class);

    private final MigrationProperties migrationProperties;
    private final ObjectProvider<AsdTurleriMigrationService> asdTurleriMigrationServiceProvider;
    private final ObjectProvider<BurolarMigrationService> burolarMigrationServiceProvider;
    private final ObjectProvider<CevapFormuMigrationService> cevapFormuMigrationServiceProvider;
    private final ObjectProvider<EvrakYetkiTurleriSeedService> evrakYetkiTurleriSeedServiceProvider;
    private final ObjectProvider<IllerMigrationService> illerMigrationServiceProvider;
    private final ObjectProvider<KadroValidationService> kadroValidationServiceProvider;
    private final ObjectProvider<OpFormuMigrationService> opFormuMigrationServiceProvider;
    private final ObjectProvider<TalepFormuMigrationService> talepFormuMigrationServiceProvider;
    private final ObjectProvider<TutanakBirimMigrationService> tutanakBirimMigrationServiceProvider;
    private final ObjectProvider<TutanakFormuMigrationService> tutanakFormuMigrationServiceProvider;

    public MigrationRunner(
            MigrationProperties migrationProperties,
            ObjectProvider<AsdTurleriMigrationService> asdTurleriMigrationServiceProvider,
            ObjectProvider<BurolarMigrationService> burolarMigrationServiceProvider,
            ObjectProvider<CevapFormuMigrationService> cevapFormuMigrationServiceProvider,
            ObjectProvider<EvrakYetkiTurleriSeedService> evrakYetkiTurleriSeedServiceProvider,
            ObjectProvider<IllerMigrationService> illerMigrationServiceProvider,
            ObjectProvider<KadroValidationService> kadroValidationServiceProvider,
            ObjectProvider<OpFormuMigrationService> opFormuMigrationServiceProvider,
            ObjectProvider<TalepFormuMigrationService> talepFormuMigrationServiceProvider,
            ObjectProvider<TutanakBirimMigrationService> tutanakBirimMigrationServiceProvider,
            ObjectProvider<TutanakFormuMigrationService> tutanakFormuMigrationServiceProvider) {
        this.migrationProperties = migrationProperties;
        this.asdTurleriMigrationServiceProvider = asdTurleriMigrationServiceProvider;
        this.burolarMigrationServiceProvider = burolarMigrationServiceProvider;
        this.cevapFormuMigrationServiceProvider = cevapFormuMigrationServiceProvider;
        this.evrakYetkiTurleriSeedServiceProvider = evrakYetkiTurleriSeedServiceProvider;
        this.illerMigrationServiceProvider = illerMigrationServiceProvider;
        this.kadroValidationServiceProvider = kadroValidationServiceProvider;
        this.opFormuMigrationServiceProvider = opFormuMigrationServiceProvider;
        this.talepFormuMigrationServiceProvider = talepFormuMigrationServiceProvider;
        this.tutanakBirimMigrationServiceProvider = tutanakBirimMigrationServiceProvider;
        this.tutanakFormuMigrationServiceProvider = tutanakFormuMigrationServiceProvider;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!migrationProperties.isEnabled()) {
            log.info("Migration is disabled. Exiting without running any migration.");
            return;
        }

        String target = migrationProperties.getTarget();
        if (!StringUtils.hasText(target) || "none".equalsIgnoreCase(target)) {
            throw new IllegalStateException("Migration is enabled, but migration.target is missing or set to none.");
        }

        if ("burolar".equalsIgnoreCase(target)) {
            BurolarMigrationService burolarMigrationService = burolarMigrationServiceProvider.getIfAvailable();
            if (burolarMigrationService == null) {
                throw new IllegalStateException("BUROLAR migration service is not available.");
            }
            burolarMigrationService.migrate();
            return;
        }

        if ("iller".equalsIgnoreCase(target)) {
            IllerMigrationService illerMigrationService = illerMigrationServiceProvider.getIfAvailable();
            if (illerMigrationService == null) {
                throw new IllegalStateException("ILLER migration service is not available.");
            }
            illerMigrationService.migrate();
            return;
        }

        if ("asd-turleri".equalsIgnoreCase(target)) {
            AsdTurleriMigrationService asdTurleriMigrationService =
                    asdTurleriMigrationServiceProvider.getIfAvailable();
            if (asdTurleriMigrationService == null) {
                throw new IllegalStateException("ASD_TURLERI migration service is not available.");
            }
            asdTurleriMigrationService.migrate();
            return;
        }

        if ("tutanak-birim".equalsIgnoreCase(target)) {
            TutanakBirimMigrationService tutanakBirimMigrationService =
                    tutanakBirimMigrationServiceProvider.getIfAvailable();
            if (tutanakBirimMigrationService == null) {
                throw new IllegalStateException("TUTANAK_BIRIM migration service is not available.");
            }
            tutanakBirimMigrationService.migrate();
            return;
        }

        if ("evrak-yetki-turleri".equalsIgnoreCase(target)) {
            EvrakYetkiTurleriSeedService evrakYetkiTurleriSeedService =
                    evrakYetkiTurleriSeedServiceProvider.getIfAvailable();
            if (evrakYetkiTurleriSeedService == null) {
                throw new IllegalStateException("EVRAK_YETKI_TURLERI seed service is not available.");
            }
            evrakYetkiTurleriSeedService.seed();
            return;
        }

        if ("talep-formu".equalsIgnoreCase(target)) {
            TalepFormuMigrationService talepFormuMigrationService =
                    talepFormuMigrationServiceProvider.getIfAvailable();
            if (talepFormuMigrationService == null) {
                throw new IllegalStateException("TALEP_FORMU migration service is not available.");
            }
            talepFormuMigrationService.migrate();
            return;
        }

        if ("cevap-formu".equalsIgnoreCase(target)) {
            CevapFormuMigrationService cevapFormuMigrationService =
                    cevapFormuMigrationServiceProvider.getIfAvailable();
            if (cevapFormuMigrationService == null) {
                throw new IllegalStateException("CEVAP_FORMU migration service is not available.");
            }
            cevapFormuMigrationService.migrate();
            return;
        }

        if ("op-formu".equalsIgnoreCase(target)) {
            OpFormuMigrationService opFormuMigrationService =
                    opFormuMigrationServiceProvider.getIfAvailable();
            if (opFormuMigrationService == null) {
                throw new IllegalStateException("OP_FORMU migration service is not available.");
            }
            opFormuMigrationService.migrate();
            return;
        }

        if ("tutanak-formu".equalsIgnoreCase(target)) {
            TutanakFormuMigrationService tutanakFormuMigrationService =
                    tutanakFormuMigrationServiceProvider.getIfAvailable();
            if (tutanakFormuMigrationService == null) {
                throw new IllegalStateException("TUTANAK_FORMU migration service is not available.");
            }
            tutanakFormuMigrationService.migrate();
            return;
        }

        if ("kadro-validation".equalsIgnoreCase(target)) {
            KadroValidationService kadroValidationService = kadroValidationServiceProvider.getIfAvailable();
            if (kadroValidationService == null) {
                throw new IllegalStateException("KADRO validation service is not available.");
            }
            kadroValidationService.validate();
            return;
        }

        throw new IllegalStateException(
                "Unknown migration.target: " + target
                        + ". Supported targets: burolar, iller, asd-turleri, tutanak-birim, "
                        + "evrak-yetki-turleri, talep-formu, cevap-formu, op-formu, tutanak-formu, "
                        + "kadro-validation."
        );
    }
}
