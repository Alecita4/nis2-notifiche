-- Conteggio delle voci della tassonomia attiva, per livello
SELECT t.nome,
       t.versione,
       v.livello,
       COUNT(*) AS numero_voci
FROM voce_tassonomia v
         JOIN tassonomia_versione t ON t.id = v.versione_id
WHERE t.attiva = TRUE
GROUP BY t.nome, t.versione, v.livello
ORDER BY CASE v.livello
             WHEN 'MACRO' THEN 1
             WHEN 'PREDICATO' THEN 2
             WHEN 'SOTTOPREDICATO' THEN 3
             ELSE 4
             END;