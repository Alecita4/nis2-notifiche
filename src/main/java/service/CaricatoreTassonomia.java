package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.LivelloTassonomia;
import it.alessia.citarella.nis2_notifiche.model.TassonomiaVersione;
import it.alessia.citarella.nis2_notifiche.model.VoceTassonomia;
import it.alessia.citarella.nis2_notifiche.repository.TassonomiaVersioneRepository;
import it.alessia.citarella.nis2_notifiche.repository.VoceTassonomiaRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * All'avvio carica nel database la tassonomia indicata in application.properties,
 * solo se quella versione non è già presente.
 */
@Component
public class CaricatoreTassonomia implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CaricatoreTassonomia.class);

    private final TassonomiaVersioneRepository versioniRepo;
    private final VoceTassonomiaRepository vociRepo;

    @Value("${tassonomia.file}")
    private Resource file;
    @Value("${tassonomia.nome}")
    private String nome;
    @Value("${tassonomia.versione}")
    private String versione;
    @Value("${tassonomia.data-pubblicazione}")
    private String dataPubblicazione;
    @Value("${tassonomia.data-acquisizione}")
    private String dataAcquisizione;

    public CaricatoreTassonomia(TassonomiaVersioneRepository versioniRepo,
                                VoceTassonomiaRepository vociRepo) {
        this.versioniRepo = versioniRepo;
        this.vociRepo = vociRepo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        Optional<TassonomiaVersione> esistente = versioniRepo.findByNomeAndVersione(nome, versione);
        if (esistente.isPresent()) {
            log.info("Tassonomia {} {} già presente: nessun caricamento", nome, versione);
            stampaConteggi(esistente.get());
            return;
        }

        // la nuova versione diventa quella attiva; le precedenti restano salvate
        for (TassonomiaVersione vecchia : versioniRepo.findByAttivaTrue()) {
            vecchia.setAttiva(false);
        }

        TassonomiaVersione nuova = new TassonomiaVersione();
        nuova.setNome(nome);
        nuova.setVersione(versione);
        nuova.setDataPubblicazione(dataPubblicazione);
        nuova.setDataAcquisizione(LocalDate.parse(dataAcquisizione));
        nuova.setFileOrigine(file.getFilename());
        nuova.setAttiva(true);
        nuova.setCaricataIl(LocalDateTime.now());
        versioniRepo.save(nuova);

        Map<String, VoceTassonomia> giaCaricate = new HashMap<>();
        for (CSVRecord riga : leggiCsv()) {
            VoceTassonomia voce = new VoceTassonomia();
            voce.setVersione(nuova);
            voce.setLivello(LivelloTassonomia.valueOf(riga.get("livello")));
            voce.setCodice(riga.get("codice"));
            voce.setNome(riga.get("nome"));
            voce.setDescrizione(riga.get("descrizione"));

            String codicePadre = riga.get("codice_padre");
            if (!codicePadre.isBlank()) {
                VoceTassonomia padre = giaCaricate.get(codicePadre);
                if (padre == null) {
                    throw new IllegalStateException("Riga " + riga.getRecordNumber()
                            + ": il padre " + codicePadre + " non esiste");
                }
                voce.setPadre(padre);
            }
            if (giaCaricate.put(voce.getCodice(), voce) != null) {
                throw new IllegalStateException("Codice duplicato: " + voce.getCodice());
            }
            vociRepo.save(voce);
        }

        log.info("Tassonomia {} {} caricata: {} voci", nome, versione, giaCaricate.size());
        stampaConteggi(nuova);
    }

    private List<CSVRecord> leggiCsv() throws IOException {
        String testo;
        try (InputStream in = file.getInputStream()) {
            testo = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        // il file salvato in UTF-8 "con BOM" inizia con un carattere invisibile: lo togliamo
        if (testo.startsWith("\uFEFF")) {
            testo = testo.substring(1);
        }
        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setHeader()
                .setSkipHeaderRecord(true)
                .build();
        try (CSVParser parser = formato.parse(new StringReader(testo))) {
            return parser.getRecords();
        }
    }

    private void stampaConteggi(TassonomiaVersione v) {
        for (LivelloTassonomia livello : LivelloTassonomia.values()) {
            log.info("  {} = {}", livello, vociRepo.countByVersioneIdAndLivello(v.getId(), livello));
        }
    }
}