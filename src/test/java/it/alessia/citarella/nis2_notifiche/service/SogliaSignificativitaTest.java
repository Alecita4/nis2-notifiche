package it.alessia.citarella.nis2_notifiche.service;


import it.alessia.citarella.nis2_notifiche.model.CondizioneRegola;
import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.StatoIncidente;
import it.alessia.citarella.nis2_notifiche.repository.IncidenteRepository;
import it.alessia.citarella.nis2_notifiche.repository.RegolaSignificativitaRepository;
import it.alessia.citarella.nis2_notifiche.repository.ServizioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

    /**
     * Verifica le regole di significatività R1-R3 caricate dal database (migrazione V3).
     * Servizi: S1 = 1.200 clienti (5% = 60), S2 = 6.000 caselle (5% = 300).
     */
    @SpringBootTest
    @ActiveProfiles("test")
    @Transactional
    class SogliaSignificativitaTest {

        @Autowired
        private ValutatoreSignificativita valutatore;
        @Autowired
        private ServizioRepository servizi;
        @Autowired
        private IncidenteRepository incidenti;
        @Autowired
        private RegolaSignificativitaRepository regole;

        /** Crea e salva un incidente "vuoto" sul servizio indicato. */
        private Incidente nuovoIncidente(String codiceServizio) {
            Incidente incidente = new Incidente();
            incidente.setServizio(servizi.findByCodice(codiceServizio).orElseThrow());
            incidente.setDataOraConoscenza(LocalDateTime.now());
            return incidenti.save(incidente);
        }

        // ---------- I due scenari richiesti dalla traccia (regola R1) ----------

        @Test
        @DisplayName("Scenario A – 31 minuti di indisponibilità: appena sopra soglia, il flusso di notifica si attiva")
        void appenaSopraSoglia() {
            // Prepara
            Incidente incidente = nuovoIncidente("S1");
            incidente.setMinutiIndisponibilita(31);

            // Esegui
            EsitoValutazione esito = valutatore.valutaEAggiorna(incidente);

            // Verifica
            assertTrue(esito.significativo());
            assertEquals(List.of("R1"), esito.regoleAttivate());
            assertEquals(StatoIncidente.SIGNIFICATIVO, incidente.getStato());
        }

        @Test
        @DisplayName("Scenario B – 30 minuti di indisponibilità: appena sotto soglia, il flusso di notifica NON si attiva")
        void appenaSottoSoglia() {
            Incidente incidente = nuovoIncidente("S1");
            incidente.setMinutiIndisponibilita(30);

            EsitoValutazione esito = valutatore.valutaEAggiorna(incidente);

            assertFalse(esito.significativo());
            assertTrue(esito.regoleAttivate().isEmpty());
            assertEquals(StatoIncidente.NON_SIGNIFICATIVO, incidente.getStato());
        }

        // ---------- Regola R2: percentuale di utenti degradati E durata ----------

        @Test
        @DisplayName("R2 – 61 clienti su 1.200 (5,08%) per 61 minuti: significativo")
        void r2SopraSoglia() {
            Incidente incidente = nuovoIncidente("S1");
            incidente.setUtentiDegradati(61);
            incidente.setMinutiDegrado(61);

            EsitoValutazione esito = valutatore.valutaEAggiorna(incidente);

            assertEquals(List.of("R2"), esito.regoleAttivate());
        }

        @Test
        @DisplayName("R2 – 60 clienti su 1.200 (esattamente 5%): NON significativo")
        void r2PercentualeEsattamenteCinque() {
            Incidente incidente = nuovoIncidente("S1");
            incidente.setUtentiDegradati(60);
            incidente.setMinutiDegrado(61);

            assertFalse(valutatore.valutaEAggiorna(incidente).significativo());
        }

        @Test
        @DisplayName("R2 – percentuale sopra soglia ma solo 60 minuti di degrado: NON significativo")
        void r2DurataInsufficiente() {
            Incidente incidente = nuovoIncidente("S1");
            incidente.setUtentiDegradati(61);
            incidente.setMinutiDegrado(60);

            assertFalse(valutatore.valutaEAggiorna(incidente).significativo());
        }

        // ---------- Regola R3: dati compromessi ----------

        @Test
        @DisplayName("R3 – dati compromessi per 301 caselle su 6.000 (5,02%): significativo")
        void r3SopraSoglia() {
            Incidente incidente = nuovoIncidente("S2");
            incidente.setDatiCompromessi(true);
            incidente.setUtentiDatiCompromessi(301);

            assertEquals(List.of("R3"), valutatore.valutaEAggiorna(incidente).regoleAttivate());
        }

        @Test
        @DisplayName("R3 – dati compromessi per 300 caselle su 6.000 (esattamente 5%): NON significativo")
        void r3SottoSoglia() {
            Incidente incidente = nuovoIncidente("S2");
            incidente.setDatiCompromessi(true);
            incidente.setUtentiDatiCompromessi(300);

            assertFalse(valutatore.valutaEAggiorna(incidente).significativo());
        }

        @Test
        @DisplayName("R3 – molti utenti coinvolti ma dati NON compromessi: NON significativo")
        void r3SenzaCompromissione() {
            Incidente incidente = nuovoIncidente("S2");
            incidente.setDatiCompromessi(false);
            incidente.setUtentiDatiCompromessi(1000);

            assertFalse(valutatore.valutaEAggiorna(incidente).significativo());
        }

        // ---------- Casi particolari ----------

        @Test
        @DisplayName("Incidente senza dati: NON significativo (dato mancante = 0)")
        void incidenteSenzaDati() {
            Incidente incidente = nuovoIncidente("S3");

            assertFalse(valutatore.valutaEAggiorna(incidente).significativo());
        }

        @Test
        @DisplayName("Più regole vere insieme: vengono riportate tutte")
        void piuRegoleInsieme() {
            Incidente incidente = nuovoIncidente("S1");
            incidente.setMinutiIndisponibilita(45);
            incidente.setUtentiDegradati(100);
            incidente.setMinutiDegrado(90);

            assertEquals(List.of("R1", "R2"), valutatore.valutaEAggiorna(incidente).regoleAttivate());
        }

        @Test
        @DisplayName("Le soglie sono dati: abbassando R1 a 20 minuti nel database, 25 minuti diventano significativi")
        void sogliaModificabileSenzaCambiareCodice() {
            CondizioneRegola condizioneR1 = regole.findByAttivaTrueOrderByCodice().get(0).getCondizioni().get(0);
            condizioneR1.setSoglia(new BigDecimal("20"));

            Incidente incidente = nuovoIncidente("S1");
            incidente.setMinutiIndisponibilita(25);

            assertTrue(valutatore.valutaEAggiorna(incidente).significativo());
        }
    }

