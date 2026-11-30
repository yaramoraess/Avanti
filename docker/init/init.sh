
#!/bin/bash
set -e

SQLCMD="/opt/mssql-tools18/bin/sqlcmd"
SERVER="sqlserver,1433"

echo "Aguardando o SQL Server iniciar..."

until "$SQLCMD" -S "$SERVER" -U sa -P "$SA_PASSWORD" -C -Q "SELECT 1" -b >/dev/null 2>&1
do
    sleep 5
done

echo "SQL Server iniciado!"

DB_EXISTS=$("$SQLCMD" -S "$SERVER" -U sa -P "$SA_PASSWORD" -C -h -1 -W -Q "SET NOCOUNT ON; SELECT CASE WHEN DB_ID(N'Avanti') IS NULL THEN 0 ELSE 1 END;" | tr -d '[:space:]')

if [ "$DB_EXISTS" = "0" ]; then
    echo "Criando o banco Avanti..."

    "$SQLCMD" -S "$SERVER" -U sa -P "$SA_PASSWORD" -C -b \
        -i /database/Criacao_Banco_Avanti_Com_Trigger.sql

    echo "Banco Avanti criado!"
else
    echo "Banco Avanti já existe. Pulando criação das tabelas."
fi

echo "Inserindo ou conferindo os dados iniciais..."

"$SQLCMD" -S "$SERVER" -U sa -P "$SA_PASSWORD" -C -b \
    -d Avanti \
    -i /database/dados_iniciais.sql

echo "Dados iniciais conferidos!"

echo "Criando ou conferindo o usuário avanti_app..."

"$SQLCMD" -S "$SERVER" -U sa -P "$SA_PASSWORD" -C -b \
    -v AppPassword="$AVANTI_DB_PASSWORD" \
    -Q "
    IF NOT EXISTS (SELECT 1 FROM sys.sql_logins WHERE name = 'avanti_app')
        CREATE LOGIN avanti_app WITH PASSWORD = '\$(AppPassword)';

    USE Avanti;

    IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'avanti_app')
        CREATE USER avanti_app FOR LOGIN avanti_app;

    ALTER ROLE db_datareader ADD MEMBER avanti_app;
    ALTER ROLE db_datawriter ADD MEMBER avanti_app;
    GRANT EXECUTE TO avanti_app;
    "

echo "Inicialização concluída!"
