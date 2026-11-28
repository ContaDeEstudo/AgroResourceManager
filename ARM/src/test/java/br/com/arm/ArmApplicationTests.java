package br.com.arm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ArmApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void gerenteCriaFuncionarioRecursoEVinculoComPersistencia() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        String email = "funcionario.sprint5@fazenda.local";

        MvcResult userResult = mvc.perform(post("/api/usuarios")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Funcionário de Teste\",\"email\":\"" + email + "\",\"password\":\"senha123\",\"profile\":\"FUNCIONARIO\",\"phone\":\"(42) 99999-0000\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile").value("FUNCIONARIO"))
                .andExpect(jsonPath("$.phone").value("(42) 99999-0000"))
                .andReturn();
        long userId = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("id").asLong();

        MvcResult resourceResult = mvc.perform(post("/api/recursos")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Recurso Teste Sprint 5\",\"type\":\"Trator\",\"model\":\"Modelo Teste\",\"manufacturer\":\"Fabricante Teste\",\"pat\":\"TEST-S5-001\",\"status\":\"Disponível\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manufacturer").value("Fabricante Teste"))
                .andReturn();
        long resourceId = objectMapper.readTree(resourceResult.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/api/vinculos")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":" + userId + ",\"resourceId\":" + resourceId + "}"))
                .andExpect(status().isOk());

        LoginContext funcionario = login(email, "senha123", "FUNCIONARIO");
        JsonNode employeeResources = recursos(funcionario);
        assertThat(employeeResources.size()).isEqualTo(1);
        assertThat(employeeResources.get(0).path("id").asLong()).isEqualTo(resourceId);

        JsonNode linkedResources = recursos(gerente);
        assertThat(findResource(linkedResources, resourceId).path("status").asText()).isEqualTo("Em uso");

        mvc.perform(delete("/api/vinculos/funcionario/" + userId)
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken()))
                .andExpect(status().isNoContent());

        JsonNode availableResources = recursos(gerente);
        assertThat(findResource(availableResources, resourceId).path("status").asText()).isEqualTo("Disponível");
    }

    @Test
    void funcionarioNaoPodeListarEquipeAdministrativaNemRegistrarHistoricoGeral() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        String email = "funcionario.permissao@fazenda.local";
        mvc.perform(post("/api/usuarios")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Funcionário Permissão\",\"email\":\"" + email + "\",\"password\":\"senha123\",\"profile\":\"FUNCIONARIO\"}"))
                .andExpect(status().isOk());

        LoginContext funcionario = login(email, "senha123", "FUNCIONARIO");
        mvc.perform(get("/api/usuarios/equipe").session(funcionario.session()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/operacoes").session(funcionario.session()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/smartfarming").session(funcionario.session()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/historico")
                        .session(funcionario.session())
                        .cookie(funcionario.csrfCookie())
                        .header("X-XSRF-TOKEN", funcionario.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"item\":\"Teste\",\"action\":\"Ação indevida\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void desativarFuncionarioEncerraVinculoEDevolveRecurso() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        String email = "funcionario.desativar@fazenda.local";
        MvcResult userResult = mvc.perform(post("/api/usuarios")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Funcionário Desativar\",\"email\":\"" + email + "\",\"password\":\"senha123\",\"profile\":\"FUNCIONARIO\"}"))
                .andExpect(status().isOk()).andReturn();
        long userId = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("id").asLong();

        MvcResult resourceResult = mvc.perform(post("/api/recursos")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Recurso Desativação\",\"type\":\"Trator\",\"pat\":\"TEST-S5-002\",\"status\":\"Disponível\"}"))
                .andExpect(status().isOk()).andReturn();
        long resourceId = objectMapper.readTree(resourceResult.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/api/vinculos")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":" + userId + ",\"resourceId\":" + resourceId + "}"))
                .andExpect(status().isOk());

        LoginContext funcionarioSession = login(email, "senha123", "FUNCIONARIO");
        mvc.perform(get("/api/recursos").session(funcionarioSession.session()))
                .andExpect(status().isOk());

        mvc.perform(patch("/api/usuarios/" + userId + "/status")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        assertThat(findResource(recursos(gerente), resourceId).path("status").asText()).isEqualTo("Disponível");
        mvc.perform(get("/api/recursos").session(funcionarioSession.session()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void operacaoMudaDeEstadoEPermanecePersistida() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        JsonNode resourceRows = recursos(gerente);
        long droneId = -1;
        for (JsonNode resource : resourceRows) {
            if ("Drone Agrícola 01".equals(resource.path("name").asText())) {
                droneId = resource.path("id").asLong();
                break;
            }
        }
        assertThat(droneId).isPositive();
        MvcResult createdResult = mvc.perform(post("/api/operacoes")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resourceId\":" + droneId + ",\"task\":\"Inspeção da lavoura\",\"field\":\"Talhão 09\",\"route\":\"Rota D-09\",\"mode\":\"Autônomo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Planejada"))
                .andReturn();
        long operationId = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(patch("/api/operacoes/" + operationId + "/iniciar")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Em operação"))
                .andExpect(jsonPath("$.progress").value(18));
        assertThat(findResource(recursos(gerente), droneId).path("status").asText()).isEqualTo("Em uso");

        MvcResult activeResult = mvc.perform(get("/api/operacoes").session(gerente.session()))
                .andExpect(status().isOk()).andReturn();
        JsonNode active = findOperation(objectMapper.readTree(activeResult.getResponse().getContentAsString()), operationId);
        assertThat(active.path("status").asText()).isEqualTo("Em operação");

        mvc.perform(patch("/api/operacoes/" + operationId + "/concluir")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Concluída"))
                .andExpect(jsonPath("$.progress").value(100));
        assertThat(findResource(recursos(gerente), droneId).path("status").asText()).isEqualTo("Disponível");
    }

    @Test
    void recursoReservadoParaOperacaoNaoPodeSerVinculado() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        String email = "funcionario.operacao@fazenda.local";
        MvcResult userResult = mvc.perform(post("/api/usuarios")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Funcionário Operação\",\"email\":\"" + email + "\",\"password\":\"senha123\",\"profile\":\"FUNCIONARIO\"}"))
                .andExpect(status().isOk()).andReturn();
        long userId = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("id").asLong();
        long droneId = -1;
        for (JsonNode resource : recursos(gerente)) {
            if ("Drone Agrícola 01".equals(resource.path("name").asText())) {
                droneId = resource.path("id").asLong();
                break;
            }
        }
        assertThat(droneId).isPositive();

        MvcResult operationResult = mvc.perform(post("/api/operacoes")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resourceId\":" + droneId + ",\"task\":\"Inspeção\",\"field\":\"Talhão 02\",\"route\":\"Rota D-02\",\"mode\":\"Autônomo\"}"))
                .andExpect(status().isOk()).andReturn();
        long operationId = objectMapper.readTree(operationResult.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/api/vinculos")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":" + userId + ",\"resourceId\":" + droneId + "}"))
                .andExpect(status().isConflict());

        mvc.perform(patch("/api/operacoes/" + operationId + "/iniciar")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken()))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/recursos/" + droneId + "/status")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Em manutenção\"}"))
                .andExpect(status().isConflict());
    }


    @Test
    void administradorPodeCriarSomenteFuncionarios() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        String adminEmail = "admin.sprint5@fazenda.local";

        mvc.perform(post("/api/usuarios")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Administrador de Teste\",\"email\":\"" + adminEmail + "\",\"password\":\"senha123\",\"profile\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile").value("ADMIN"));

        LoginContext admin = login(adminEmail, "senha123", "ADMIN");
        mvc.perform(post("/api/usuarios")
                        .session(admin.session())
                        .cookie(admin.csrfCookie())
                        .header("X-XSRF-TOKEN", admin.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Funcionário do Admin\",\"email\":\"funcionario.admin@fazenda.local\",\"password\":\"senha123\",\"profile\":\"FUNCIONARIO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile").value("FUNCIONARIO"));

        mvc.perform(get("/api/usuarios/equipe").session(admin.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].profile").value("FUNCIONARIO"));

        mvc.perform(post("/api/usuarios")
                        .session(admin.session())
                        .cookie(admin.csrfCookie())
                        .header("X-XSRF-TOKEN", admin.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Outro Administrador\",\"email\":\"admin.nao.permitido@fazenda.local\",\"password\":\"senha123\",\"profile\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void dadosDuplicadosRetornamConflito() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        String email = "duplicado.sprint5@fazenda.local";
        String userJson = "{\"name\":\"Usuário Duplicado\",\"email\":\"" + email + "\",\"password\":\"senha123\",\"profile\":\"FUNCIONARIO\"}";

        mvc.perform(post("/api/usuarios")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content(userJson))
                .andExpect(status().isOk());
        mvc.perform(post("/api/usuarios")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content(userJson))
                .andExpect(status().isConflict());

        String resourceJson = "{\"name\":\"Recurso com Patrimônio Duplicado\",\"type\":\"Trator\",\"pat\":\"DUP-S5-001\",\"status\":\"Disponível\"}";
        mvc.perform(post("/api/recursos")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content(resourceJson))
                .andExpect(status().isOk());
        mvc.perform(post("/api/recursos")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content(resourceJson))
                .andExpect(status().isConflict());
    }

    @Test
    void requisicoesSemStatusNaoAlteramUsuariosNemRecursos() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        String email = "status.validacao@fazenda.local";
        MvcResult userResult = mvc.perform(post("/api/usuarios")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Usuário Status\",\"email\":\"" + email + "\",\"password\":\"senha123\",\"profile\":\"FUNCIONARIO\"}"))
                .andExpect(status().isOk()).andReturn();
        long userId = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(patch("/api/usuarios/" + userId + "/status")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        MvcResult usersResult = mvc.perform(get("/api/usuarios/equipe").session(gerente.session()))
                .andExpect(status().isOk()).andReturn();
        JsonNode users = objectMapper.readTree(usersResult.getResponse().getContentAsString());
        boolean userRemainsActive = false;
        for (JsonNode user : users) {
            if (email.equals(user.path("email").asText())) {
                userRemainsActive = user.path("active").asBoolean();
                break;
            }
        }
        assertThat(userRemainsActive).isTrue();

        MvcResult resourceResult = mvc.perform(post("/api/recursos")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Recurso Status\",\"type\":\"Trator\",\"pat\":\"STATUS-S5-001\",\"status\":\"Disponível\"}"))
                .andExpect(status().isOk()).andReturn();
        long resourceId = objectMapper.readTree(resourceResult.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(patch("/api/recursos/" + resourceId + "/status")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        assertThat(findResource(recursos(gerente), resourceId).path("status").asText()).isEqualTo("Disponível");
    }

    @Test
    void loginExigePerfilCorrespondenteAConta() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        String email = "funcionario.perfil@fazenda.local";
        mvc.perform(post("/api/usuarios")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Funcionário Perfil\",\"email\":\"" + email + "\",\"password\":\"senha123\",\"profile\":\"FUNCIONARIO\"}"))
                .andExpect(status().isOk());

        MvcResult csrfResult = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        String token = objectMapper.readTree(csrfResult.getResponse().getContentAsString()).get("token").asText();
        Cookie cookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/auth/login").cookie(cookie).header("X-XSRF-TOKEN", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"senha123\",\"profile\":\"ADMIN\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void atualizarRecursoPersisteNovosDadosEStatus() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        MvcResult created = mvc.perform(post("/api/recursos")
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Recurso para Atualização\",\"type\":\"Trator\",\"model\":\"Modelo Inicial\",\"pat\":\"ATUAL-S5-001\",\"status\":\"Disponível\"}"))
                .andExpect(status().isOk()).andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(put("/api/recursos/" + id)
                        .session(gerente.session()).cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Recurso Atualizado\",\"type\":\"Trator\",\"model\":\"Modelo Atualizado\",\"manufacturer\":\"Fabricante Teste\",\"pat\":\"ATUAL-S5-001\",\"status\":\"Em manutenção\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Recurso Atualizado"))
                .andExpect(jsonPath("$.manufacturer").value("Fabricante Teste"))
                .andExpect(jsonPath("$.status").value("Em manutenção"));

        assertThat(findResource(recursos(gerente), id).path("model").asText()).isEqualTo("Modelo Atualizado");
    }

    @Test
    void dadosAgricolasSaoConsultadosAtualizadosEProgramadosPelaApi() throws Exception {
        LoginContext gerente = login("gerente@fazenda.local", "123456", "GERENTE");
        MvcResult initialResult = mvc.perform(get("/api/smartfarming").session(gerente.session()))
                .andExpect(status().isOk()).andReturn();
        JsonNode initial = objectMapper.readTree(initialResult.getResponse().getContentAsString());
        assertThat(initial.path("fields").size()).isEqualTo(12);
        assertThat(initial.path("sensors").size()).isEqualTo(9);
        assertThat(initial.path("forecast").size()).isEqualTo(5);
        assertThat(initial.path("irrigation").size()).isEqualTo(6);
        assertThat(initial.path("agriHistory").size()).isGreaterThanOrEqualTo(6);

        mvc.perform(post("/api/smartfarming/telemetria/atualizar")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sensors.length()").value(9));

        mvc.perform(post("/api/smartfarming/irrigacao/programar")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken()))
                .andExpect(status().isOk());
        MvcResult scheduledResult = mvc.perform(get("/api/smartfarming").session(gerente.session()))
                .andExpect(status().isOk()).andReturn();
        JsonNode scheduled = objectMapper.readTree(scheduledResult.getResponse().getContentAsString());
        long scheduledCount = 0;
        for (JsonNode item : scheduled.path("irrigation")) {
            if ("Programada".equals(item.path("status").asText())) scheduledCount++;
        }
        assertThat(scheduledCount).isGreaterThanOrEqualTo(4);

        mvc.perform(patch("/api/smartfarming/alertas/informativos/visualizar")
                        .session(gerente.session())
                        .cookie(gerente.csrfCookie())
                        .header("X-XSRF-TOKEN", gerente.csrfToken()))
                .andExpect(status().isOk());
        MvcResult alertsResult = mvc.perform(get("/api/smartfarming").session(gerente.session()))
                .andExpect(status().isOk()).andReturn();
        JsonNode afterAlerts = objectMapper.readTree(alertsResult.getResponse().getContentAsString());
        for (JsonNode alert : afterAlerts.path("alerts")) {
            assertThat(alert.path("level").asText()).isNotEqualTo("Informativo");
        }
    }

    private JsonNode findOperation(JsonNode operations, long id) {
        for (JsonNode operation : operations) {
            if (operation.path("id").asLong() == id) return operation;
        }
        throw new AssertionError("Operação " + id + " não encontrada na resposta da API.");
    }

    private JsonNode recursos(LoginContext context) throws Exception {
        MvcResult result = mvc.perform(get("/api/recursos").session(context.session()))
                .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private JsonNode findResource(JsonNode resources, long id) {
        for (JsonNode resource : resources) {
            if (resource.path("id").asLong() == id) return resource;
        }
        throw new AssertionError("Recurso " + id + " não encontrado na resposta da API.");
    }

    private LoginContext login(String email, String password, String profile) throws Exception {
        MvcResult csrfResult = mvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode csrfJson = objectMapper.readTree(csrfResult.getResponse().getContentAsString());
        String token = csrfJson.get("token").asText();
        Cookie cookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        assertThat(cookie).isNotNull();

        MvcResult loginResult = mvc.perform(post("/api/auth/login")
                        .cookie(cookie)
                        .header("X-XSRF-TOKEN", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\",\"profile\":\"" + profile + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();
        return new LoginContext(session, cookie, token);
    }

    private record LoginContext(MockHttpSession session, Cookie csrfCookie, String csrfToken) {}
}
