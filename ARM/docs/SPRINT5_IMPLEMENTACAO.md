# Implementação Sprint 5 — ARM

## Integrações implementadas nesta versão

- A interface HTML é servida por Spring Boot em `src/main/resources/static/index.html`.
- Os cadastros de usuários, funcionários, recursos, vínculos, operações autônomas e o histórico operacional utilizam endpoints REST.
- Os dados são persistidos em banco relacional H2 em arquivo, acessado por Spring Data JPA/Hibernate. A aplicação não depende de PostgreSQL nem Docker para iniciar.
- A autenticação utiliza Spring Security, senha BCrypt e sessão HTTP.
- O backend valida permissões por perfil; a interface apenas acompanha essas permissões e não substitui a autorização do servidor. O estado ativo e o perfil são revalidados em cada chamada à API, impedindo que sessões antigas continuem acessando o sistema após desativação ou mudança de perfil.
- A atribuição de recurso cria um vínculo e altera o status para `Em uso`; o encerramento do vínculo libera o recurso.
- O planejamento, início e conclusão de operações autônomas são persistidos e geram registros no histórico. Um veículo não pode receber uma nova operação enquanto possuir outra planejada ou em andamento.
- Ao iniciar uma operação, o recurso passa para `Em uso`; ao concluir, retorna para `Disponível`.
- Recursos reservados por operações planejadas ou em andamento não podem ser vinculados a funcionários nem ter seus dados/status alterados. A interface também os remove das opções de seleção.
- Os dados dos módulos Smart Farming são consultados pela API e persistidos em tabelas próprias: talhões, sensores, clima atual, previsão, recomendações de irrigação, alertas e histórico agrícola.
- A atualização de leituras altera os valores dos sensores e da estação meteorológica no banco, atualiza a umidade dos talhões associados e registra eventos no histórico agrícola.
- O agendamento de irrigação altera o status das recomendações e registra o evento no histórico agrícola. Alertas informativos marcados como vistos deixam de aparecer na lista de alertas ativos.
- O módulo de relatórios exporta um arquivo CSV com os dados atuais de talhões, recursos, operações, irrigação, alertas e clima; a ação também é registrada no histórico administrativo.

## Banco de dados local

O ambiente padrão utiliza H2 em arquivo, armazenado em `arm-data/arm.mv.db`. O banco é criado na primeira execução e preservado entre reinicializações da aplicação. Não é necessário instalar PostgreSQL ou Docker.

## Ainda precisa ser validado no ambiente da equipe

1. Iniciar a aplicação com JDK 21 e Maven (ou pelo NetBeans) e confirmar a criação do banco H2.
2. Executar os fluxos de login, criação de usuário, criação/edição de recurso, vinculação/desvinculação e planejamento/início/conclusão de operações.
3. Encerrar e iniciar novamente a aplicação e conferir a persistência dos registros no arquivo H2.
4. Validar os limites de acesso dos três perfis com requisições à API, não apenas pela interface.
5. Conferir os commits e publicar o projeto integrado no repositório GitHub da equipe.

## Limites da integração nesta etapa

Os dados iniciais dos módulos Smart Farming são cadastrados no banco durante a primeira inicialização e podem ser consultados e atualizados pela aplicação. A atualização de telemetria utiliza variações geradas pelo próprio sistema: este pacote não implementa conexão com sensores físicos, equipamentos agrícolas reais ou provedores meteorológicos externos. A previsão meteorológica também é mantida no banco como conjunto de registros previamente cadastrados.

## Testes automatizados preparados

A suíte `src/test/java/br/com/arm/ArmApplicationTests.java` contém onze cenários de integração executados com o perfil `test` e H2 em memória. A cobertura inclui criação de usuário, recurso e vínculo; consulta de recursos limitada ao funcionário autenticado; bloqueio de permissões administrativas; desativação de funcionário e liberação do recurso; ciclo de vida de operações autônomas; bloqueio de veículos reservados; limites de criação do Administrador; duplicidade de e-mail e patrimônio; validação de requisições sem status; login com perfil incorreto; atualização de recursos; e consulta/atualização dos dados do módulo Smart Farming.

Executar no diretório do projeto:

```bash
mvn clean test
```

No Windows, também é possível iniciar a execução pelo arquivo `executar-testes.bat`. Os relatórios Surefire são gerados em `target/surefire-reports`. A execução real precisa ser feita no ambiente com Maven; registre os resultados, os logs e as evidências na documentação da Sprint 6, sem presumir aprovação antes de rodar a suíte. O roteiro está em `docs/TESTES_SPRINT6.md`.
