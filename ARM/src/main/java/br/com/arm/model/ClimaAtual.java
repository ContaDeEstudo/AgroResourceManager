package br.com.arm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "clima_atual")
public class ClimaAtual {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime atualizadoEm;
    @Column(nullable = false)
    private double temperatura;
    @Column(nullable = false)
    private double sensacao;
    @Column(nullable = false)
    private int umidade;
    @Column(nullable = false)
    private double vento;
    @Column(nullable = false)
    private double chuva;
    @Column(nullable = false)
    private int pressao;
    @Column(nullable = false)
    private int indiceUv;
    @Column(nullable = false)
    private int visibilidade;

    public ClimaAtual() {}
    public Long getId() { return id; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }
    public double getSensacao() { return sensacao; }
    public void setSensacao(double sensacao) { this.sensacao = sensacao; }
    public int getUmidade() { return umidade; }
    public void setUmidade(int umidade) { this.umidade = umidade; }
    public double getVento() { return vento; }
    public void setVento(double vento) { this.vento = vento; }
    public double getChuva() { return chuva; }
    public void setChuva(double chuva) { this.chuva = chuva; }
    public int getPressao() { return pressao; }
    public void setPressao(int pressao) { this.pressao = pressao; }
    public int getIndiceUv() { return indiceUv; }
    public void setIndiceUv(int indiceUv) { this.indiceUv = indiceUv; }
    public int getVisibilidade() { return visibilidade; }
    public void setVisibilidade(int visibilidade) { this.visibilidade = visibilidade; }
}
