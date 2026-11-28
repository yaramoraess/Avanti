
USE Avanti;
GO

-- DICIONARIO DE DADOS
-- Consulta a estrutura das tabelas do banco Avanti.

SELECT
    t.name AS Tabela,
    c.name AS Coluna,
    ty.name AS TipoDeDado,

    -- Exibe o tamanho das colunas
    CASE
        WHEN ty.name IN ('varchar', 'char', 'varbinary', 'binary')
            THEN CAST(c.max_length AS VARCHAR(10))
        WHEN ty.name IN ('nvarchar', 'nchar')
            THEN CAST(c.max_length / 2 AS VARCHAR(10))
        WHEN ty.name IN ('decimal', 'numeric')
            THEN CAST(c.precision AS VARCHAR(10))
            + ',' + CAST(c.scale AS VARCHAR(10))
        ELSE NULL
        END AS Tamanho,

    -- Informa se a coluna permite valores nulos
    CASE
        WHEN c.is_nullable = 1 THEN 'SIM'
        ELSE 'NAO'
        END AS PermiteNulo,

    -- Identifica chave primária
    CASE
        WHEN EXISTS (
            SELECT 1
            FROM sys.index_columns ic
                     INNER JOIN sys.indexes i
                                ON i.object_id = ic.object_id
                                    AND i.index_id = ic.index_id
            WHERE ic.object_id = c.object_id
              AND ic.column_id = c.column_id
              AND i.is_primary_key = 1
        ) THEN 'SIM'
        ELSE 'NAO'
        END AS ChavePrimaria,

    -- Identifica chave estrangeira
    CASE
        WHEN EXISTS (
            SELECT 1
            FROM sys.foreign_key_columns fkc
            WHERE fkc.parent_object_id = c.object_id
              AND fkc.parent_column_id = c.column_id
        ) THEN 'SIM'
        ELSE 'NAO'
        END AS ChaveEstrangeira,

    -- Exibe o valor padrão, quando existir
    dc.definition AS ValorPadrao,

    -- Identifica colunas com incremento automático
    CASE
        WHEN c.is_identity = 1 THEN 'SIM'
        ELSE 'NAO'
        END AS AutoIncremento

FROM sys.tables t
         INNER JOIN sys.columns c
                    ON t.object_id = c.object_id
         INNER JOIN sys.types ty
                    ON c.user_type_id = ty.user_type_id
         LEFT JOIN sys.default_constraints dc
                   ON c.default_object_id = dc.object_id

WHERE t.name IN (
                 'Usuario',
                 'Candidato',
                 'Empresa',
                 'Vaga',
                 'Curriculo',
                 'Candidatura'
    )

ORDER BY
    t.name,
    c.column_id;
GO
