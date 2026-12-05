USE musicstream;

-- Registrar el catalogo musical general
INSERT INTO catalogos (nombre)
SELECT 'Catalogo Musical General'
    WHERE NOT EXISTS (
    SELECT 1 FROM catalogos
);