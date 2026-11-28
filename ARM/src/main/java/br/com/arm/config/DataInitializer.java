package br.com.arm.config;

import br.com.arm.model.*;
import br.com.arm.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner init(UsuarioRepository usuarios, RecursoRepository recursos,
                           OperacaoRepository operacoes, TalhaoRepository talhoes,
                           SensorRepository sensores, ClimaAtualRepository clima,
                           PrevisaoClimaticaRepository previsoes,
                           RecomendacaoIrrigacaoRepository irrigacoes,
                           AlertaRepository alertas, HistoricoAgricolaRepository historicoAgricola,
                           PasswordEncoder encoder,
                           @Value("${arm.bootstrap.manager-email:gerente@fazenda.local}") String managerEmail,
                           @Value("${arm.bootstrap.manager-password:123456}") String managerPassword) {
        return args -> {
            if (usuarios.findByEmailIgnoreCase(managerEmail).isEmpty()) {
                usuarios.save(new Usuario("Roberto Mendes", managerEmail,
                        encoder.encode(managerPassword), Perfil.GERENTE));
            }
            if (recursos.count() == 0) seedResources(recursos);
            if (operacoes.count() == 0) seedOperations(operacoes, recursos);
            if (talhoes.count() == 0) seedFields(talhoes);
            if (sensores.count() == 0) seedSensors(sensores);
            if (clima.count() == 0) seedWeather(clima);
            if (previsoes.count() == 0) seedForecast(previsoes);
            if (irrigacoes.count() == 0) seedIrrigation(irrigacoes);
            if (alertas.count() == 0) seedAlerts(alertas);
            if (historicoAgricola.count() == 0) seedAgriculturalHistory(historicoAgricola);
        };
    }

    private void seedResources(RecursoRepository recursos) {
        List<String[]> initial = List.of(
            new String[]{"Trator 01","Trator","Massey Ferguson 6713","PAT-001",""},
            new String[]{"Trator 02","Trator","John Deere 6110J","PAT-002",""},
            new String[]{"Colheitadeira 01","Colheitadeira","New Holland TC 5090","PAT-003",""},
            new String[]{"Pulverizador 01","Pulverizador","Jacto Uniport 3030","PAT-004",""},
            new String[]{"Plantadeira 01","Plantadeira","Precision 11L","PAT-005",""},
            new String[]{"Trator Autônomo 01","Trator Autônomo","ARM AutoTrac X1","AUT-001","TM-01"},
            new String[]{"Colheitadeira Autônoma 01","Colheitadeira Autônoma","ARM Harvest X1","AUT-002","CM-01"},
            new String[]{"Pulverizador Autônomo 01","Pulverizador Autônomo","ARM Spray X1","AUT-003","PM-01"},
            new String[]{"Plantadeira Autônoma 01","Plantadeira Autônoma","ARM Seed X1","AUT-004","NM-01"},
            new String[]{"Robô de Monitoramento Agrícola 01","Robô de Monitoramento","ARM Scout 01","ROB-001","RSM-01"},
            new String[]{"Robô de Monitoramento Agrícola 02","Robô de Monitoramento","ARM Scout 01","ROB-002","RSM-02"},
            new String[]{"Robô de Monitoramento Agrícola 03","Robô de Monitoramento","ARM Scout 01","ROB-003","RSM-03"},
            new String[]{"Drone Agrícola 01","Drone Agrícola","ARM AirScan 01","DRN-001","DS-01"},
            new String[]{"Drone Agrícola 02","Drone Agrícola","ARM AirScan 01","DRN-002","DS-02"}
        );
        for (String[] item : initial) {
            Recurso recurso = new Recurso();
            recurso.setNome(item[0]);
            recurso.setTipo(item[1]);
            recurso.setModelo(item[2]);
            recurso.setPatrimonio(item[3]);
            recurso.setSensorId(item[4].isBlank() ? null : item[4]);
            recurso.setStatus(StatusRecurso.DISPONIVEL);
            recursos.save(recurso);
        }
    }

    private void seedOperations(OperacaoRepository operacoes, RecursoRepository recursos) {
        criarOperacaoInicial(operacoes, recursos, "Trator Autônomo 01", "Semeadura", "Talhão 05", "Rota A-05", "Planejada", 0);
        criarOperacaoInicial(operacoes, recursos, "Colheitadeira Autônoma 01", "Colheita", "Talhão 08", "Rota C-08", "Planejada", 0);
        criarOperacaoInicial(operacoes, recursos, "Pulverizador Autônomo 01", "Pulverização localizada", "Talhão 11", "Rota P-11", "Planejada", 0);
        criarOperacaoInicial(operacoes, recursos, "Robô de Monitoramento Agrícola 01", "Coleta de solo", "Talhão 03", "Rota M-03", "Concluída", 100);
    }

    private void criarOperacaoInicial(OperacaoRepository operacoes, RecursoRepository recursos,
                                      String nomeRecurso, String atividade, String talhao, String rota,
                                      String status, int progresso) {
        recursos.findByNomeIgnoreCase(nomeRecurso).ifPresent(recurso -> {
            Operacao operacao = new Operacao();
            operacao.setRecurso(recurso);
            operacao.setAtividade(atividade);
            operacao.setTalhao(talhao);
            operacao.setRota(rota);
            operacao.setModo("Autônomo");
            operacao.setStatus(status);
            operacao.setProgresso(progresso);
            operacoes.save(operacao);
        });
    }

    private void seedFields(TalhaoRepository repository) {
        Object[][] rows = {
            {"Talhão 01","Soja",18.5,54,91,"Programada","—",0.78},
            {"Talhão 02","Milho",22.1,48,86,"Recomendada","—",0.72},
            {"Talhão 03","Soja",16.7,61,94,"Aguardar","SM-03 / RSM-01",0.84},
            {"Talhão 04","Trigo",14.2,63,88,"Aguardar","—",0.76},
            {"Talhão 05","Milho",21.4,51,82,"Recomendada","TM-01",0.69},
            {"Talhão 06","Soja",19.8,58,90,"Aguardar","—",0.80},
            {"Talhão 07","Milho",23.5,57,89,"Aguardar","SM-07 / RSM-02",0.79},
            {"Talhão 08","Soja",20.3,44,77,"Urgente","CM-01",0.64},
            {"Talhão 09","Trigo",15.6,67,93,"Aguardar","—",0.82},
            {"Talhão 10","Soja",17.9,59,88,"Aguardar","—",0.77},
            {"Talhão 11","Milho",24.2,52,84,"Recomendada","—",0.70},
            {"Talhão 12","Soja",18.1,66,95,"Aguardar","SM-12 / RSM-03",0.86}
        };
        for (Object[] row : rows) {
            Talhao t = new Talhao();
            t.setNome((String) row[0]); t.setCultura((String) row[1]); t.setArea(((Number) row[2]).doubleValue());
            t.setUmidadeSolo(((Number) row[3]).intValue()); t.setSaudeCultura(((Number) row[4]).intValue());
            t.setIrrigacao((String) row[5]); t.setSensores((String) row[6]); t.setNdvi(((Number) row[7]).doubleValue());
            repository.save(t);
        }
    }

    private void seedSensors(SensorRepository repository) {
        LocalDateTime now = LocalDateTime.now();
        Object[][] rows = {
            {"RSM-01","Sensor Robô 01","ROB-001","Robô de Monitoramento Agrícola 01","Conectado",24.6,67,61,6.4,72,9.8,2.1,98,"Talhão 03","Móvel",-20},
            {"RSM-02","Sensor Robô 02","ROB-002","Robô de Monitoramento Agrícola 02","Conectado",26.1,63,57,6.1,81,11.2,0.8,96,"Talhão 07","Móvel",-17},
            {"RSM-03","Sensor Robô 03","ROB-003","Robô de Monitoramento Agrícola 03","Conectado",23.8,71,66,6.6,68,7.5,1.4,99,"Talhão 12","Móvel",-14},
            {"TM-01","Telemetria Trator Autônomo 01","AUT-001","Trator Autônomo 01","Conectado",0.0,0,0,0.0,0,0.0,0.0,97,"Talhão 05","Máquina",-12},
            {"CM-01","Telemetria Colheitadeira Autônoma 01","AUT-002","Colheitadeira Autônoma 01","Conectado",0.0,0,0,0.0,0,0.0,0.0,95,"Talhão 08","Máquina",-10},
            {"WM-01","Estação Meteorológica Fazenda","WEATHER","Estação Meteorológica 01","Conectado",25.2,68,0,0.0,74,10.1,1.8,99,"Sede da Fazenda","Estação",-8},
            {"SM-03","Sensor de Solo Talhão 03","FIELD-03","Talhão 03","Conectado",24.4,69,61,6.4,71,0.0,0.9,98,"Talhão 03","Solo",-6},
            {"SM-07","Sensor de Solo Talhão 07","FIELD-07","Talhão 07","Conectado",25.9,64,57,6.1,80,0.0,0.5,97,"Talhão 07","Solo",-4},
            {"SM-12","Sensor de Solo Talhão 12","FIELD-12","Talhão 12","Conectado",23.7,72,66,6.6,67,0.0,1.1,99,"Talhão 12","Solo",-2}
        };
        for (Object[] row : rows) {
            Sensor s = new Sensor();
            s.setId((String) row[0]); s.setNome((String) row[1]); s.setRobotId((String) row[2]);
            s.setEquipamento((String) row[3]); s.setStatus((String) row[4]); s.setTemperatura(((Number) row[5]).doubleValue());
            s.setUmidade(((Number) row[6]).intValue()); s.setSolo(((Number) row[7]).intValue()); s.setPh(((Number) row[8]).doubleValue());
            s.setLuminosidade(((Number) row[9]).intValue()); s.setVento(((Number) row[10]).doubleValue()); s.setChuva(((Number) row[11]).doubleValue());
            s.setSinal(((Number) row[12]).intValue()); s.setArea((String) row[13]); s.setTipo((String) row[14]);
            s.setUltimaLeitura(now.plusMinutes(((Number) row[15]).intValue()));
            repository.save(s);
        }
    }

    private void seedWeather(ClimaAtualRepository repository) {
        ClimaAtual w = new ClimaAtual();
        w.setAtualizadoEm(LocalDateTime.now()); w.setTemperatura(25.2); w.setSensacao(26.0);
        w.setUmidade(68); w.setVento(10.1); w.setChuva(1.8); w.setPressao(1017);
        w.setIndiceUv(6); w.setVisibilidade(12);
        repository.save(w);
    }

    private void seedForecast(PrevisaoClimaticaRepository repository) {
        String[][] rows = {{"Hoje","☀","17","27","20","10"},{"Sex","⛅","18","26","35","12"},
                {"Sáb","🌧","17","23","68","15"},{"Dom","🌦","16","24","55","13"},{"Seg","☀","17","28","18","9"}};
        for (int i = 0; i < rows.length; i++) {
            PrevisaoClimatica p = new PrevisaoClimatica();
            p.setDia(rows[i][0]); p.setIcone(rows[i][1]); p.setMinima(Integer.parseInt(rows[i][2]));
            p.setMaxima(Integer.parseInt(rows[i][3])); p.setProbabilidadeChuva(Integer.parseInt(rows[i][4]));
            p.setVento(Integer.parseInt(rows[i][5])); p.setOrdem(i);
            repository.save(p);
        }
    }

    private void seedIrrigation(RecomendacaoIrrigacaoRepository repository) {
        Object[][] rows = {
            {"Talhão 02","Milho",48,55,"18 mm","42 min","Umidade abaixo do limite; previsão de chuva baixa nas próximas 24 h.","Recomendada"},
            {"Talhão 05","Milho",51,56,"14 mm","34 min","Déficit moderado e evapotranspiração elevada.","Recomendada"},
            {"Talhão 08","Soja",44,58,"24 mm","58 min","Déficit alto; prioridade elevada para evitar estresse hídrico.","Urgente"},
            {"Talhão 11","Milho",52,56,"10 mm","24 min","Déficit leve; monitorar antes da próxima janela.","Recomendada"},
            {"Talhão 03","Soja",61,56,"0 mm","—","Umidade adequada e possibilidade de precipitação.","Aguardar"},
            {"Talhão 07","Milho",57,56,"0 mm","—","Umidade dentro da faixa operacional.","Aguardar"}
        };
        for (Object[] row : rows) {
            RecomendacaoIrrigacao r = new RecomendacaoIrrigacao();
            r.setTalhao((String) row[0]); r.setCultura((String) row[1]); r.setUmidadeSolo(((Number) row[2]).intValue());
            r.setLimite(((Number) row[3]).intValue()); r.setLamina((String) row[4]); r.setDuracao((String) row[5]);
            r.setMotivo((String) row[6]); r.setStatus((String) row[7]);
            repository.save(r);
        }
    }

    private void seedAlerts(AlertaRepository repository) {
        LocalDateTime now = LocalDateTime.now();
        criarAlerta(repository, "Irrigação", "Déficit hídrico no Talhão 08", "Umidade do solo em 44%, abaixo do limite configurado.", "Alta", now.minusMinutes(4));
        criarAlerta(repository, "Clima", "Chuva prevista para o fim de semana", "Probabilidade elevada de precipitação no sábado.", "Média", now.minusMinutes(20));
        criarAlerta(repository, "Sensor", "Telemetria dentro dos parâmetros", "Todos os sensores ativos apresentam sinal acima de 95%.", "Informativo", now.minusMinutes(5));
    }

    private void criarAlerta(AlertaRepository repository, String tipo, String titulo, String detalhe,
                             String nivel, LocalDateTime data) {
        Alerta a = new Alerta(); a.setTipo(tipo); a.setTitulo(titulo); a.setDetalhe(detalhe);
        a.setNivel(nivel); a.setCriadoEm(data); a.setVisualizado(false); repository.save(a);
    }

    private void seedAgriculturalHistory(HistoricoAgricolaRepository repository) {
        LocalDateTime now = LocalDateTime.now();
        Object[][] rows = {
            {"Talhão 08","Soja","44%","20%","0,64","Urgente","Umidade abaixo do limite",-1},
            {"Talhão 05","Milho","51%","20%","0,69","Recomendada","Déficit moderado",-2},
            {"Talhão 12","Soja","66%","20%","0,86","Aguardar","Umidade adequada",-3},
            {"Talhão 03","Soja","61%","35%","0,84","Aguardar","Precipitação prevista",-18},
            {"Talhão 11","Milho","52%","18%","0,70","Recomendada","Déficit leve",-24},
            {"Talhão 07","Milho","57%","55%","0,79","Aguardar","Faixa operacional normal",-36}
        };
        for (Object[] row : rows) {
            HistoricoAgricola h = new HistoricoAgricola();
            h.setTalhao((String) row[0]); h.setCultura((String) row[1]); h.setUmidadeSolo((String) row[2]);
            h.setChuva((String) row[3]); h.setNdvi((String) row[4]); h.setIrrigacao((String) row[5]);
            h.setEvento((String) row[6]); h.setDataHora(now.plusHours(((Number) row[7]).intValue()));
            repository.save(h);
        }
    }
}
