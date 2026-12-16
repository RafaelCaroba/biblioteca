# biblioteca
Sistema Online de Biblioteca.

## Executar com Docker Compose

Com o Docker Desktop iniciado, execute na raiz do projeto:

```shell
docker compose up --build
```

A API fica disponível em `http://localhost:8080` e o PostgreSQL em `localhost:5432`.
A aplicação aguarda o banco ficar disponível e o Flyway aplica as migrações na inicialização.
Para verificar a API, acesse `http://localhost:8080/livros`.

Para encerrar os serviços, pressione `Ctrl+C` e execute `docker compose down`.
Os dados do banco permanecem no volume `postgres_data` entre execuções.
Não remova esse volume caso queira preservar os dados.

A senha padrão do PostgreSQL é destinada somente ao ambiente local. Ela pode ser definida
pela variável de ambiente `POSTGRES_PASSWORD` antes de iniciar os serviços. Em um volume
já inicializado, alterar essa variável não modifica a senha existente no banco.

O Compose reutiliza o volume existente: se ele contiver dados ou um schema antigo, faça
backup e verifique a compatibilidade das migrações antes de iniciar a aplicação.

## Documentação da API

Com a aplicação em execução, acesse a interface interativa em
`http://localhost:8080/swagger-ui.html`. O documento OpenAPI em JSON está disponível em
`http://localhost:8080/v3/api-docs`.

O Swagger UI permite enviar requisições que alteram dados reais do banco configurado.
Use uma base de testes para experimentar os fluxos. As operações incluem regras de negócio,
filtros, paginação, exemplos de entrada e respostas de erro. Os IDs nos exemplos são
ilustrativos e devem ser substituídos por IDs existentes.
