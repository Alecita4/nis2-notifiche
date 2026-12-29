-- Struttura del database: elenco di tabelle e colonne
-- (usata per costruire il diagramma ER e il dizionario dei dati in docs/database.md)
SELECT table_name       AS tabella,
       column_name      AS colonna,
       data_type        AS tipo,
       character_maximum_length AS lunghezza,
       is_nullable      AS puo_essere_vuota
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name <> 'flyway_schema_history'
ORDER BY table_name, ordinal_position;

-- Chiavi esterne: quale colonna punta a quale tabella
SELECT tc.table_name   AS tabella,
       kcu.column_name AS colonna,
       ccu.table_name  AS tabella_collegata
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu ON tc.constraint_name = kcu.constraint_name
JOIN information_schema.constraint_column_usage ccu ON ccu.constraint_name = tc.constraint_name
WHERE tc.constraint_type = 'FOREIGN KEY'
ORDER BY tc.table_name, kcu.column_name;