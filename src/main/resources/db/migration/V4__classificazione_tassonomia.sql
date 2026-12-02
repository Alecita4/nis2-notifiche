-- La gravità ora si prende dal predicato Severity della TC-ACN: la scala propria non serve più
ALTER TABLE incidente DROP COLUMN gravita;

-- Classificazione corrente dell'incidente, collegata alle voci della tassonomia
ALTER TABLE incidente ADD COLUMN tipo_minaccia_id BIGINT;
ALTER TABLE incidente ADD COLUMN impatto_id       BIGINT;
ALTER TABLE incidente ADD COLUMN severita_id      BIGINT;

ALTER TABLE incidente ADD CONSTRAINT fk_incidente_tipo_minaccia
    FOREIGN KEY (tipo_minaccia_id) REFERENCES voce_tassonomia(id);
ALTER TABLE incidente ADD CONSTRAINT fk_incidente_impatto
    FOREIGN KEY (impatto_id) REFERENCES voce_tassonomia(id);
ALTER TABLE incidente ADD CONSTRAINT fk_incidente_severita
    FOREIGN KEY (severita_id) REFERENCES voce_tassonomia(id);