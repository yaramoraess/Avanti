USE Avanti;
GO

-- 1. Ao excluir um candidato, excluir seus currículos
ALTER TABLE Curriculo
DROP CONSTRAINT FK_Curriculo_Candidato;
GO

ALTER TABLE Curriculo
    ADD CONSTRAINT FK_Curriculo_Candidato
        FOREIGN KEY (candidato_id)
            REFERENCES Candidato(usuario_id)
            ON DELETE CASCADE;
GO

-- 2. Ao excluir um candidato, excluir suas candidaturas
ALTER TABLE Candidatura
DROP CONSTRAINT FK_Candidatura_Candidato;
GO

ALTER TABLE Candidatura
    ADD CONSTRAINT FK_Candidatura_Candidato
        FOREIGN KEY (candidato_id)
            REFERENCES Candidato(usuario_id)
            ON DELETE CASCADE;
GO

-- 3. Ao excluir uma empresa, excluir suas vagas
ALTER TABLE Vaga
DROP CONSTRAINT FK_Vaga_Empresa;
GO

ALTER TABLE Vaga
    ADD CONSTRAINT FK_Vaga_Empresa
        FOREIGN KEY (empresa_usuario_id)
            REFERENCES Empresa(usuario_id)
            ON DELETE CASCADE;
GO

-- 4. Ao excluir uma vaga, excluir suas candidaturas
ALTER TABLE Candidatura
DROP CONSTRAINT FK_Candidatura_Vaga;
GO

ALTER TABLE Candidatura
    ADD CONSTRAINT FK_Candidatura_Vaga
        FOREIGN KEY (vaga_id)
            REFERENCES Vaga(id)
            ON DELETE CASCADE;
GO