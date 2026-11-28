# ARM — Agro Resource Manager

Sistema web interno da Fazenda Boa Colheita, com cadastro e controle de usuários, funcionários, recursos agrícolas e vinculações. A interface Smart Farming é servida pela aplicação Spring Boot e consome a API REST.

## Tecnologias

- Java 21
- Spring Boot 3.5.4
- Spring Web / REST
- Spring Security (sessão e controle de acesso por perfil)
- Spring Data JPA / Hibernate
- H2 Database (banco relacional em arquivo)
- HTML, CSS e JavaScript
- Maven

## Banco de dados: H2 em arquivo

A aplicação utiliza H2 como banco de dados relacional padrão. O H2 é executado dentro da própria aplicação, portanto **não é necessário instalar PostgreSQL, Docker ou iniciar um servidor de banco separado**.

A base fica armazenada localmente em `arm-data/arm.mv.db`. Como o banco utiliza modo arquivo, os registros permanecem salvos quando a aplicação é encerrada e continuam disponíveis na próxima inicialização. O Hibernate atualiza a estrutura das tabelas com `spring.jpa.hibernate.ddl-auto=update`.

A conexão padrão é configurada em `src/main/resources/application.properties`:

- URL: `jdbc:h2:file:./arm-data/arm;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE`
- Usuário: `sa`
- Senha: em branco

Para personalizar a conexão, podem ser definidas as variáveis `ARM_DB_URL`, `ARM_DB_USER` e `ARM_DB_PASSWORD`. Não apague a pasta `arm-data` enquanto desejar preservar os registros locais.

> O H2 é utilizado para facilitar o desenvolvimento, a demonstração e os testes locais. É um banco relacional real com persistência em arquivo, mas não é PostgreSQL. Caso a equipe decida posteriormente padronizar o projeto em PostgreSQL, será necessário adicionar o driver correspondente e ajustar a configuração de conexão.

## O que é persistido

- Usuários e seus perfis de acesso (senhas armazenadas com BCrypt).
- Funcionários vinculados às respectivas contas, incluindo telefone e matrícula.
- Recursos agrícolas, incluindo tipo, modelo, fabricante, patrimônio, status e identificador de sensor.
- Vinculações ativas e encerradas entre funcionários e recursos.
- Operações autônomas, incluindo planejamento, início, progresso e conclusão.
- Histórico de operações administrativas, vinculações e movimentações principais.
- Talhões, cultura, área, umidade do solo, saúde da lavoura e NDVI.
- Cadastro dos sensores, estado de conexão e última leitura registrada.
- Condições meteorológicas atuais e previsão dos próximos dias.
- Recomendações de irrigação e alteração de status para programada.
- Relatório consolidado exportável em CSV com os dados atuais dos módulos.
- Alertas ativos e histórico agrícola.

Ao iniciar uma operação, o veículo passa para o status `Em uso`; ao concluí-la, retorna para `Disponível`. Veículos reservados por operações planejadas não podem ser vinculados a funcionários ou alterados até que a operação seja concluída ou cancelada (o cancelamento ainda não faz parte desta versão).

Os dados dos módulos agrícolas são carregados da API e persistidos no H2. A ação de atualização de leituras altera os valores registrados no banco e atualiza o histórico agrícola. Esta versão ainda não recebe telemetria de sensores físicos nem consulta provedores meteorológicos externos; a atualização é executada pela própria aplicação.

## Requisitos

- JDK 21.
- Maven 3.9 ou superior (ou execução do projeto Maven pelo NetBeans).
- Não é necessário PostgreSQL nem Docker.

## Executar no Windows

1. Extraia o ZIP em uma pasta local.
2. Abra a pasta `ARM` pelo NetBeans como projeto Maven, ou entre nessa pasta pelo Explorador de Arquivos.
3. Para iniciar pelo Windows, execute `iniciar-arm.bat`. O script procura o Maven incluído no NetBeans 22 e, se não o encontrar, tenta usar o Maven configurado no `PATH`. Também utiliza o JDK 21 no caminho padrão quando `JAVA_HOME` ainda não estiver configurado.
4. Como alternativa, no terminal aberto na pasta `ARM`, execute `mvn spring-boot:run` (ou o `mvn.cmd` incluído no NetBeans).
5. Acesse `http://localhost:8080`.

A interface HTML é servida pelo próprio Spring Boot; não abra `index.html` diretamente pelo Explorador de Arquivos, pois as chamadas REST dependem do servidor.

A primeira inicialização cria a pasta `arm-data` automaticamente pelo script de inicialização. Se executar o Maven diretamente, crie essa pasta na raiz do projeto antes de iniciar. Os dados ficam nessa pasta; não a apague se quiser preservá-los.

## Acesso inicial

Na primeira execução, o sistema cria um usuário Gerente e cadastra os recursos iniciais da fazenda, caso as tabelas estejam vazias.

- Perfil: Gerente
- E-mail: `gerente@fazenda.local`
- Senha inicial: `123456`

Altere essa senha antes de qualquer uso fora do ambiente acadêmico. O usuário Gerente pode cadastrar Administradores e Funcionários; Administradores podem cadastrar apenas Funcionários.

## Modelo persistido

- `Usuario` 1 — 0..1 `Funcionario`
- `Funcionario` 1 — 0..* `Vinculo`
- `Recurso` 1 — 0..* `Vinculo`
- `Recurso` 1 — 0..* `Operacao`
- `Usuario` 1 — 0..* `Historico` (autor das ações)
- `Funcionario` 1 — 0..* `Historico` (funcionário relacionado à movimentação, quando aplicável)
- `Talhao`, `Sensor`, `ClimaAtual`, `PrevisaoClimatica`, `RecomendacaoIrrigacao`, `Alerta` e `HistoricoAgricola` mantêm os registros dos módulos Smart Farming.

O módulo de Operações Autônomas também é persistido: planejamento, início, status, progresso e conclusão ficam registrados. Para o uso acadêmico local, a criação/atualização automática do esquema facilita a inicialização. Para produção, recomenda-se substituir essa estratégia por migrações controladas (por exemplo, Flyway) e credenciais seguras.

## Principais endpoints REST

- `GET /api/auth/csrf` — inicializa o token CSRF.
- `POST /api/auth/login` — autentica e cria sessão.
- `GET /api/auth/me` — retorna o usuário autenticado.
- `POST /api/auth/logout` — encerra a sessão.
- `GET /api/usuarios/equipe` — lista contas que o usuário pode administrar.
- `POST /api/usuarios` e `PUT /api/usuarios/{id}` — cria e atualiza contas.
- `GET /api/recursos`, `POST /api/recursos`, `PUT /api/recursos/{id}` — consulta e mantém recursos.
- `PATCH /api/recursos/{id}/status` — altera o status do recurso.
- `GET /api/vinculos`, `POST /api/vinculos`, `DELETE /api/vinculos/funcionario/{usuarioId}` — gerencia vínculos.
- `GET /api/operacoes`, `POST /api/operacoes` — consulta e planejamento de operações autônomas.
- `PATCH /api/operacoes/{id}/iniciar` e `PATCH /api/operacoes/{id}/concluir` — atualiza o estado das operações.
- `GET /api/historico` — histórico administrativo.
- `GET /api/historico/meu` — histórico relacionado ao funcionário autenticado.
- `POST /api/historico` — registra uma ação da interface.
- `GET /api/smartfarming` — consulta talhões, sensores, clima, previsão, irrigação, alertas e histórico agrícola.
- `POST /api/smartfarming/telemetria/atualizar` — atualiza leituras, indicadores relacionados e histórico agrícola.
- `POST /api/smartfarming/irrigacao/programar` — persiste o agendamento das recomendações aplicáveis.
- `PATCH /api/smartfarming/alertas/informativos/visualizar` — marca alertas informativos como vistos.

As rotas administrativas também são protegidas no backend. Ocultar botões na interface não é usado como único mecanismo de autorização. O backend revalida se a conta continua ativa e se o perfil da sessão corresponde ao perfil atual cadastrado; sessões antigas são encerradas quando a conta é desativada ou tem o perfil alterado.

## Testes automatizados

Executar a suíte automatizada com:

```bash
mvn clean test
```

A aplicação utiliza H2 em arquivo por padrão. Os testes automatizados usam uma base H2 em memória separada, para manter cada execução isolada e não alterar os dados de demonstração. A suíte preparada contém 11 cenários de integração, cobrindo:

- criação de usuários, recursos e vínculos, consulta dos recursos permitidos ao funcionário e desvinculação;
- restrições de acesso dos perfis, incluindo o limite de criação de usuários do Administrador;
- desativação de funcionário, encerramento do vínculo e liberação do recurso;
- rejeição de e-mail e patrimônio duplicados;
- validação de requisições sem o campo de status;
- autenticação com conferência do perfil informado;
- atualização e persistência dos dados de recursos;
- ciclo de vida de operação autônoma e proteção de veículos reservados;
- consulta, atualização de leituras, programação de irrigação e visualização de alertas do módulo Smart Farming.

Execute a suíte no ambiente de desenvolvimento com `mvn clean test` ou pelo arquivo `executar-testes.bat` no Windows. Os relatórios Surefire são gerados em `target/surefire-reports`. Registre data, commit, quantidade de testes aprovados/reprovados e evidências no documento de testes da equipe. O guia de automação está em `docs/TESTES_SPRINT6.md`.
