# Agro Resource Manager (ARM)

O **Agro Resource Manager (ARM)** é um sistema web acadêmico voltado ao gerenciamento de recursos e funcionários de uma propriedade agrícola. O cenário utilizado no projeto é a **Fazenda Boa Colheita**.

A aplicação reúne operações administrativas, controle de acesso por perfil, gerenciamento de máquinas e equipamentos, vinculação de recursos a funcionários e módulos de apoio à gestão agrícola, incluindo consulta meteorológica e integração preparada para recebimento de leituras IoT.

## Estrutura do repositório

```text
AgroResourceManager/
├── .github/
│   └── workflows/
│       └── ci.yml          # Integração contínua pelo GitHub Actions
└── ARM/
    ├── pom.xml
    ├── src/
    ├── arm-data/           # Banco H2 local (não versionar)
    ├── README.md
    └── docs/
```

> Os comandos de compilação, teste e inicialização devem ser executados dentro da pasta `ARM`, onde está o `pom.xml`.

## Tecnologias principais

- Java 21
- Spring Boot 3.5.4
- Maven
- Spring Web e API REST
- Spring Security
- Spring Data JPA e Hibernate
- H2 2.3.232 (banco em arquivo no ambiente local e banco em memória nos testes)
- HTML, CSS e JavaScript no frontend
- GitHub e GitHub Actions para versionamento e integração contínua
- Open-Meteo para dados meteorológicos

## Funcionalidades

- Autenticação e controle de acesso para Gerente, Administrador e Funcionário.
- Cadastro e gerenciamento de usuários e funcionários, conforme as permissões de cada perfil.
- Cadastro, consulta e atualização de recursos agrícolas, como máquinas, veículos e equipamentos.
- Vinculação de recursos a funcionários e acompanhamento dos responsáveis.
- Atualização da situação de recursos, incluindo disponibilidade, manutenção e fora de serviço.
- Consulta de informações meteorológicas atuais e previsão por meio da Open-Meteo.
- Módulos de acompanhamento agrícola, sensores, histórico e relatórios disponíveis na aplicação.
- Endpoint autenticado por chave para recebimento de leituras IoT.

Consulte o [README da aplicação](ARM/README.md) e os documentos em [`ARM/docs`](ARM/docs/) para conhecer a execução, arquitetura, integrações, testes e operação do sistema.

## Situação de automação

O workflow de **integração contínua (CI)** do GitHub Actions está configurado no repositório. A cada envio de alterações (`push`) ou abertura/atualização de pull request, ele configura o Java 21, executa `mvn clean verify` na pasta `ARM` e disponibiliza o JAR gerado como artefato da execução. Este projeto implementa somente CI: não há configuração de entrega contínua (CD) nem deploy automatizado.

## Execução rápida no Windows

1. Instale o JDK 21.
2. Abra o CMD na pasta `ARM`.
3. Configure as variáveis necessárias para o ambiente local, conforme [`docs/INSTALACAO_E_EXECUCAO.md`](ARM/docs/INSTALACAO_E_EXECUCAO.md).
4. Execute `mvn clean test` para rodar os testes.
5. Execute `mvn spring-boot:run` para iniciar a aplicação.
6. Acesse `http://localhost:8080`.

## Documentação

- [Instalação e execução](ARM/docs/INSTALACAO_E_EXECUCAO.md)
- [Arquitetura e módulos](ARM/docs/ARQUITETURA_E_MODULOS.md)
- [Manual do usuário](ARM/docs/MANUAL_DO_USUARIO.md)
- [Integrações meteorológica e IoT](ARM/docs/INTEGRACOES.md)
- [Testes e qualidade](ARM/docs/TESTES_E_QUALIDADE.md)
- [Integração contínua (CI) com GitHub Actions](ARM/docs/CI_CD.md)
- [Evolução e próximos passos](ARM/docs/ROADMAP.md)

## Observação sobre dados e segurança

O banco H2 local pode conter registros utilizados durante o desenvolvimento. Não publique o diretório `arm-data`, cópias de segurança, arquivos `.env`, credenciais ou chaves de integração. Configure credenciais por variáveis de ambiente e nunca as inclua no código-fonte ou no repositório.
