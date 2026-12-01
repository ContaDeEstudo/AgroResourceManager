# Testes e qualidade

## Estratégia

A qualidade do ARM é verificada por testes automatizados do backend e por verificações manuais das principais jornadas da interface.

Os testes automatizados utilizam o ecossistema Spring Boot Test e executam a aplicação em um contexto controlado. O perfil `test` utiliza H2 em memória (`armtest`) e desabilita a consulta meteorológica agendada, evitando dependência de serviços externos durante a suíte.

## Execução local

Na pasta que contém o `pom.xml`, execute:

```cmd
mvn clean test
```

Para validar também a fase de verificação e empacotamento Maven:

```cmd
mvn clean verify
```

Os relatórios do Maven Surefire são gerados em:

```text
target/surefire-reports/
```

## Resultado registrado

Na execução registrada em 23/11/2026, a suíte apresentou:

| Indicador | Resultado |
|---|---:|
| Testes executados | 12 |
| Falhas | 0 |
| Erros | 0 |
| Ignorados | 0 |
| Resultado Maven | `BUILD SUCCESS` |

Esse resultado representa aquela execução específica. Sempre consulte a aba **Actions** do GitHub para verificar o resultado do commit mais recente.

## Cobertura funcional observada

A suíte inclui verificações de operações do backend, permissões e integrações. Entre os cenários registrados estão:

- criação e gerenciamento de registros de usuários, funcionários, recursos e vínculos;
- restrições de acesso conforme o perfil;
- atualização de informações e persistência;
- recebimento de leitura IoT com chave de integração e identificação da origem;
- respostas de erro para chave de integração inválida.

A cobertura exata deve ser conferida na classe de teste `ArmApplicationTests` e no relatório Surefire da versão atual do repositório.

## Exemplo de defeito encontrado e corrigido

Durante a verificação manual da vinculação de recursos, o seletor nativo de funcionários apresentava a lista de opções visualmente cortada na tela. Isso dificultava a escolha do colaborador.

A interface foi ajustada para utilizar um componente de seleção personalizado, com uma lista própria de opções. Após a alteração, foi possível selecionar o funcionário e concluir a vinculação, mantendo o vínculo persistido após atualizar a página e entrar novamente no sistema.

## Testes manuais recomendados

- Acessar o sistema com os perfis previstos e conferir as opções disponíveis.
- Cadastrar e consultar funcionário.
- Cadastrar e consultar recurso.
- Vincular funcionário a recurso disponível e conferir o responsável.
- Alterar a situação de um recurso e conferir a atualização.
- Atualizar a consulta meteorológica e conferir o resultado nos logs.
- Verificar o recebimento IoT com chave válida e a rejeição de chave inválida.
- Encerrar a sessão e confirmar que o acesso exige autenticação.

Registre data, branch, commit, resultado e evidências de cada rodada relevante de testes.
