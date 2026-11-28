# ARM — Plano de automação de testes (Sprint 6)

## Ambiente

- Java 21.
- Maven 3.9 ou superior (ou execução pelo NetBeans).
- Spring Boot Test, JUnit 5, MockMvc e Spring Security Test.
- Banco H2 em arquivo para a execução local da aplicação.
- Banco H2 em memória no perfil `test`, isolado dos dados locais da aplicação.
- Não é necessário PostgreSQL nem Docker.

## Como executar

No Windows, executar `executar-testes.bat` na pasta raiz do projeto.

No terminal, executar:

```bash
mvn clean test
```

Os relatórios Surefire são gerados em `target/surefire-reports`. A execução dos testes automatizados utiliza H2 em memória e não altera os dados persistidos na base local `arm-data/arm.mv.db`.

## Cobertura automatizada preparada

| ID sugerido | Cenário | Verificação principal |
|---|---|---|
| CT-01 | Gerente cadastra funcionário, recurso e vínculo | Criação, consulta e encerramento do vínculo; recurso fica disponível novamente. |
| CT-02 | Acesso do funcionário | Funcionário consulta somente seus recursos e não acessa rotas administrativas. |
| CT-03 | Desativação de funcionário | A conta é desativada, o vínculo é encerrado e o recurso é liberado. |
| CT-04 | Ciclo de vida de operação autônoma | Operação passa por Planejada, Em operação e Concluída; estado do recurso é atualizado. |
| CT-05 | Recurso reservado | Recurso com operação pendente não pode ser vinculado ou alterado. |
| CT-06 | Permissões do Administrador | Administrador pode cadastrar Funcionário, mas não outro Administrador. |
| CT-07 | Dados duplicados | E-mail e patrimônio duplicados são rejeitados. |
| CT-08 | Requisições sem status | Ausência do campo de status retorna erro e não altera os registros. |
| CT-09 | Perfil informado no login | A autenticação é recusada quando o perfil informado não corresponde à conta. |
| CT-10 | Atualização de recurso | Nome, modelo, fabricante e status são atualizados e consultados. |
| CT-11 | Módulo Smart Farming | Talhões, sensores, previsão, irrigação, telemetria, alertas e histórico são consultados e atualizados. |

## Registro da execução real

Preencher somente depois de executar `mvn clean test`:

- Data/hora da execução:
- Versão/commit testado:
- Total de testes:
- Aprovados:
- Reprovados:
- Ignorados:
- Resultado geral:
- Local das evidências/logs:

## Limites conhecidos

A suíte utiliza H2 em memória para isolar os testes automatizados. Ela não substitui a validação manual da persistência da aplicação local, que utiliza H2 em arquivo. Também não comprova integração com sensores físicos ou provedores meteorológicos externos. O módulo Smart Farming mantém os registros iniciais no banco e permite atualizá-los pela API; não há integração física de telemetria nesta versão.
