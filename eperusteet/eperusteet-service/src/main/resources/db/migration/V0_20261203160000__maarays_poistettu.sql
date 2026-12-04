ALTER TABLE maarays ADD COLUMN julkaistu_ennen_poistoa boolean NOT NULL DEFAULT false;

UPDATE maarays
SET tila = 'POISTETTU', julkaistu_ennen_poistoa = true
WHERE tila = 'JULKAISTU'
  AND peruste_id IN (SELECT id FROM peruste WHERE tila = 'POISTETTU');
