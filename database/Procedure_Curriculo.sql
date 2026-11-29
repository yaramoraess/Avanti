

    USE Avanti;
    GO

    -- STORED PROCEDURE: consulta os currículos cadastrados
    -- Retorna os dados dos currículos e as informações dos candidatos.
    -- Permite consultar essas informações sem alterar os registros.

    CREATE OR ALTER PROCEDURE SP_Listar_Curriculos
        AS
    BEGIN
        -- Evita mensagens adicionais de contagem de linhas afetarem o retorno
        SET NOCOUNT ON;

        -- Seleciona os dados dos currículos e dos respectivos candidatos
    SELECT
        c.id AS CurriculoID,
        c.candidato_id AS CandidatoID,
        u.nome AS NomeCandidato,
        u.email AS Email,
        c.caminho_pdf AS CaminhoPDF,
        c.resumo_profissional AS ResumoProfissional,
        c.ativo AS Ativo,
        c.data_cadastro AS DataCadastro

    -- Tabela principal dos currículos
    FROM Curriculo c

             -- Relaciona o currículo ao candidato
             INNER JOIN Candidato ca
                        ON c.candidato_id = ca.usuario_id

        -- Busca os dados pessoais do candidato
             INNER JOIN Usuario u
                        ON ca.usuario_id = u.id

    -- Ordena os currículos do mais recente para o mais antigo
    ORDER BY c.data_cadastro DESC;
    END;
    GO

    -- Para executar a procedure, utilize:
    -- EXEC SP_Listar_Curriculos;
