# Manual do usuário

## 1. Acessar o sistema

1. Inicie a aplicação Spring Boot.
2. Abra `http://localhost:8080` no navegador.
3. Selecione o perfil correspondente à conta e informe e-mail e senha.
4. Após a autenticação, o sistema apresenta as opções disponíveis para aquele perfil.

Não compartilhe credenciais. A conta inicial de gerente utilizada na demonstração local deve ter sua senha alterada antes de qualquer utilização fora desse ambiente.

## 2. Perfis

- **Gerente:** possui as permissões administrativas mais amplas, incluindo administração de usuários, funcionários e recursos.
- **Administrador:** executa atividades de gerenciamento operacional autorizadas para esse perfil.
- **Funcionário:** consulta as informações e os recursos disponibilizados para sua conta.

As opções exibidas podem variar conforme o perfil autenticado.

## 3. Gerenciar funcionários

1. Acesse a opção de funcionários ou equipe.
2. Consulte os registros existentes.
3. Para incluir um colaborador, utilize a opção de novo cadastro e preencha os campos solicitados.
4. Salve o cadastro e confira se o funcionário aparece na listagem.
5. Para alterar informações, abra o registro correspondente, edite os dados permitidos e salve.

A criação e a administração de contas dependem das permissões do perfil.

## 4. Gerenciar recursos

1. Acesse a opção **Recursos**.
2. Consulte máquinas, veículos e equipamentos cadastrados.
3. Para cadastrar um item, selecione a opção de novo recurso e informe os dados solicitados, como nome, tipo, modelo, fabricante, patrimônio e identificador de sensor, quando aplicável.
4. Salve e confira o item na listagem.
5. Para atualizar a situação operacional, utilize a ação correspondente ao recurso.

Os estados operacionais permitem indicar se um equipamento está disponível, em manutenção ou fora de serviço, conforme as opções oferecidas pela interface.

## 5. Vincular um recurso a um funcionário

1. Acesse a área de vinculações.
2. Escolha o funcionário ativo.
3. Selecione um recurso disponível.
4. Confirme a vinculação.
5. Confira a listagem para verificar o responsável associado ao recurso.

A disponibilidade do recurso é considerada durante a seleção. Ao encerrar uma vinculação, confira se o histórico e a situação do recurso foram atualizados.

## 6. Consultar o clima

1. Acesse a área de clima.
2. Consulte as condições meteorológicas apresentadas.
3. Utilize a opção de atualização manual quando desejar solicitar uma nova consulta.

A aplicação também realiza tentativas automáticas de atualização a cada 15 minutos. Se a consulta externa falhar, os últimos dados persistidos podem continuar sendo exibidos; por isso, considere a data/hora da última atualização, quando apresentada pela interface, ao interpretar os valores.

## 7. Sensores e leituras IoT

A área de sensores permite consultar os registros disponibilizados pelo sistema. A ingestão de leituras externas utiliza uma API protegida por chave de integração. As instruções técnicas para integração de um dispositivo ou simulador estão em [`INTEGRACOES.md`](INTEGRACOES.md).

A presença de um sensor cadastrado na interface não significa necessariamente que exista um dispositivo físico conectado. Verifique a origem da leitura informada pelo sistema.

## 8. Histórico e relatórios

Utilize as opções de histórico e relatórios para consultar os registros disponíveis para seu perfil. A quantidade de informações apresentada depende das permissões da conta e dos dados persistidos.

## 9. Encerrar a sessão

Utilize a opção de sair/logout disponibilizada na interface. Em computadores compartilhados, sempre encerre a sessão após terminar a utilização.
