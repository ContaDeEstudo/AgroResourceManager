# Integração contínua (CI) com GitHub Actions

## Objetivo

O repositório utiliza GitHub Actions para executar automaticamente a validação do projeto. O workflow foi configurado para ser acionado em eventos de `push`, `pull_request` e também pode ser iniciado manualmente pela opção `workflow_dispatch`.

O arquivo de configuração fica na raiz do repositório:

```text
.github/workflows/ci.yml
```

Como o código da aplicação e o `pom.xml` estão dentro da pasta `ARM`, o workflow define esse diretório como local de trabalho das etapas Maven.

## Etapas executadas

1. Baixar o código do repositório.
2. Configurar o JDK 21 (Temurin).
3. Preparar o cache das dependências Maven, utilizando `ARM/pom.xml` como referência.
4. Exibir as versões do Java e do Maven.
5. Executar `mvn clean verify`, que compila a aplicação, executa os testes automatizados e valida o empacotamento.
6. Armazenar o JAR gerado como artefato da execução, com retenção configurada de sete dias.

## Como consultar uma execução

1. Abra o repositório no GitHub.
2. Acesse a aba **Actions**.
3. Selecione a execução mais recente do workflow **CI - Testes e Build do ARM**.
4. Abra o job e confira se todas as etapas terminaram com sucesso.
5. Quando necessário, baixe o artefato `arm-application` na seção de artefatos da execução.

Uma execução aprovada indica que os comandos automatizados do workflow foram concluídos com sucesso para aquele commit. Isso não substitui testes manuais da interface nem comprova, por si só, o funcionamento de integrações externas em outros ambientes.

## Escopo desta implementação

A automação implementada neste projeto é **somente integração contínua (CI)**. Ela verifica as alterações por meio de compilação, testes e empacotamento automatizados no GitHub Actions.

**Não foi implementado pipeline de entrega contínua (CD), deploy automático ou publicação do sistema em uma plataforma de hospedagem. Esses itens não fazem parte do escopo desta entrega.** O JAR disponibilizado pelo workflow é um artefato para download; sua geração não significa que a aplicação foi publicada ou está acessível pela internet.

## Cuidados com credenciais

Senhas, chaves de integração IoT e outras credenciais privadas não devem ser incluídas no repositório. Os testes automatizados utilizam a configuração de teste do projeto; não é necessário inserir no workflow a chave IoT utilizada no ambiente local.
