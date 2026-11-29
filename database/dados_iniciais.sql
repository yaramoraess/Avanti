
USE Avanti;
GO

SET QUOTED_IDENTIFIER ON;
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

-- =============================================
-- 1. VALIDAR OS 6 USUARIOS
-- =============================================

IF NOT EXISTS (SELECT 1 FROM Usuario WHERE email = 'ana.silva@avanti.com')
    OR NOT EXISTS (SELECT 1 FROM Usuario WHERE email = 'bruno.santos@avanti.com')
    OR NOT EXISTS (SELECT 1 FROM Usuario WHERE email = 'carla.oliveira@avanti.com')
    OR NOT EXISTS (SELECT 1 FROM Usuario WHERE email = 'contato@techsolutions.com')
    OR NOT EXISTS (SELECT 1 FROM Usuario WHERE email = 'contato@inovasistemas.com')
    OR NOT EXISTS (SELECT 1 FROM Usuario WHERE email = 'contato@devnordeste.com')
BEGIN
    THROW 50001, 'Cadastre primeiro os seis usuarios pela API do Avanti.', 1;
END;

BEGIN TRY
BEGIN TRANSACTION;

    -- =============================================
    -- 2. CADASTRO DOS 3 CANDIDATOS
    -- =============================================

INSERT INTO Candidato (
    usuario_id,
    data_nascimento,
    objetivo_profissional
)
SELECT
    u.id,
    dados.data_nascimento,
    dados.objetivo
FROM (
         SELECT 'ana.silva@avanti.com' AS email,
                CAST('2000-05-15' AS DATE) AS data_nascimento,
                'Atuar como desenvolvedor Java' AS objetivo

         UNION ALL

         SELECT 'bruno.santos@avanti.com',
                CAST('1998-08-20' AS DATE),
                'Atuar como analista de sistemas'

         UNION ALL

         SELECT 'carla.oliveira@avanti.com',
                CAST('2001-03-10' AS DATE),
                'Atuar como desenvolvedora Full Stack'
     ) dados
         INNER JOIN Usuario u ON u.email = dados.email
WHERE NOT EXISTS (
    SELECT 1
    FROM Candidato c
    WHERE c.usuario_id = u.id
);

-- =============================================
-- 3. CADASTRO DAS 3 EMPRESAS
-- =============================================

INSERT INTO Empresa (
    usuario_id,
    razao_social,
    cnpj,
    descricao
)
SELECT
    u.id,
    dados.razao_social,
    dados.cnpj,
    dados.descricao
FROM (
         SELECT
             'contato@techsolutions.com' AS email,
             'Tech Solutions LTDA' AS razao_social,
             '12345678000190' AS cnpj,
             'Empresa de desenvolvimento de software' AS descricao

         UNION ALL

         SELECT
             'contato@inovasistemas.com',
             'Inova Sistemas LTDA',
             '23456789000101',
             'Empresa de solucoes tecnologicas'

         UNION ALL

         SELECT
             'contato@devnordeste.com',
             'Dev Nordeste LTDA',
             '34567890000112',
             'Empresa de consultoria e tecnologia'
     ) dados
         INNER JOIN Usuario u ON u.email = dados.email
WHERE NOT EXISTS (
    SELECT 1
    FROM Empresa e
    WHERE e.usuario_id = u.id
);

-- =============================================
-- 4. CADASTRO DAS 3 VAGAS
-- =============================================

INSERT INTO Vaga (
    titulo,
    descricao,
    area_atuacao,
    localizacao,
    tipo_contrato,
    salario,
    status,
    empresa_usuario_id
)
SELECT
    dados.titulo,
    dados.descricao,
    'Tecnologia',
    dados.localizacao,
    dados.tipo_contrato,
    dados.salario,
    'ATIVA',
    u.id
FROM (
         SELECT
             'contato@techsolutions.com' AS email,
             'Desenvolvedor Java Junior' AS titulo,
             'Desenvolvimento de aplicacoes utilizando Java e Spring Boot.' AS descricao,
             'Recife - PE' AS localizacao,
             'CLT' AS tipo_contrato,
             CAST(3500.00 AS DECIMAL(10,2)) AS salario

         UNION ALL

         SELECT
             'contato@inovasistemas.com',
             'Analista de Sistemas',
             'Analise de requisitos e documentacao de sistemas.',
             'Olinda - PE',
             'CLT',
             CAST(4200.00 AS DECIMAL(10,2))

         UNION ALL

         SELECT
             'contato@devnordeste.com',
             'Desenvolvedor Full Stack',
             'Desenvolvimento de aplicacoes web front-end e back-end.',
             'Paulista - PE',
             'PJ',
             CAST(5000.00 AS DECIMAL(10,2))
     ) dados
         INNER JOIN Usuario u ON u.email = dados.email
WHERE NOT EXISTS (
    SELECT 1
    FROM Vaga v
    WHERE v.titulo = dados.titulo
      AND v.empresa_usuario_id = u.id
);

-- =============================================
-- 5. CADASTRO DOS 3 CURRICULOS
-- =============================================

INSERT INTO Curriculo (
    candidato_id,
    caminho_pdf,
    resumo_profissional,
    ativo
)
SELECT
    c.usuario_id,
    dados.caminho_pdf,
    dados.resumo,
    1
FROM (
         SELECT
             'ana.silva@avanti.com' AS email,
             'curriculos/ana_silva.pdf' AS caminho_pdf,
             'Experiencia academica em Java, Spring Boot e SQL Server.' AS resumo

         UNION ALL

         SELECT
             'bruno.santos@avanti.com',
             'curriculos/bruno_santos.pdf',
             'Conhecimentos em analise de sistemas e levantamento de requisitos.'

         UNION ALL

         SELECT
             'carla.oliveira@avanti.com',
             'curriculos/carla_oliveira.pdf',
             'Conhecimentos em desenvolvimento Full Stack e aplicacoes web.'
     ) dados
         INNER JOIN Usuario u ON u.email = dados.email
         INNER JOIN Candidato c ON c.usuario_id = u.id
WHERE NOT EXISTS (
    SELECT 1
    FROM Curriculo cr
    WHERE cr.candidato_id = c.usuario_id
      AND cr.ativo = 1
);

-- =============================================
-- 6. CADASTRO DAS 3 CANDIDATURAS
-- =============================================

INSERT INTO Candidatura (
    candidato_id,
    vaga_id,
    status
)
SELECT
    c.usuario_id,
    v.id,
    dados.status
FROM (
         SELECT
             'ana.silva@avanti.com' AS candidato_email,
             'contato@techsolutions.com' AS empresa_email,
             'ENVIADA' AS status

         UNION ALL

         SELECT
             'bruno.santos@avanti.com',
             'contato@inovasistemas.com',
             'EM_ANALISE'

         UNION ALL

         SELECT
             'carla.oliveira@avanti.com',
             'contato@devnordeste.com',
             'ENVIADA'
     ) dados
         INNER JOIN Usuario uc ON uc.email = dados.candidato_email
         INNER JOIN Candidato c ON c.usuario_id = uc.id
         INNER JOIN Usuario ue ON ue.email = dados.empresa_email
         INNER JOIN Vaga v ON v.empresa_usuario_id = ue.id
WHERE NOT EXISTS (
    SELECT 1
    FROM Candidatura ca
    WHERE ca.candidato_id = c.usuario_id
      AND ca.vaga_id = v.id
);

COMMIT TRANSACTION;

PRINT 'Dados iniciais cadastrados com sucesso!';

END TRY
BEGIN CATCH

IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;

    THROW;

END CATCH;

-- =============================================
-- 7. CONFERENCIA DOS REGISTROS
-- =============================================

SELECT 'Usuario' AS Tabela, COUNT(*) AS Total FROM Usuario
UNION ALL
SELECT 'Candidato', COUNT(*) FROM Candidato
UNION ALL
SELECT 'Empresa', COUNT(*) FROM Empresa
UNION ALL
SELECT 'Vaga', COUNT(*) FROM Vaga
UNION ALL
SELECT 'Curriculo', COUNT(*) FROM Curriculo
UNION ALL
SELECT 'Candidatura', COUNT(*) FROM Candidatura
UNION ALL
SELECT 'Historico_Curriculo', COUNT(*) FROM Historico_Curriculo;

-- Conferir vagas
SELECT id, titulo, empresa_usuario_id
FROM Vaga
ORDER BY id;

-- Conferir candidaturas
SELECT id, candidato_id, vaga_id, status
FROM Candidatura
ORDER BY id;

-- Conferir historico
SELECT *
FROM Historico_Curriculo;
