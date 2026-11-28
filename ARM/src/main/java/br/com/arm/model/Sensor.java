package br.com.arm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensores")
public class Sensor {
    @Id
    @Column(length = 30)
    private String id;
    @Column(nullable = false, length = 120)
    private String nome;
    @Column(length = 30)
    private String robotId;
    @Column(length = 120)
    private String equipamento;
    @Column(nullable = false, length = 20)
    private String status;
    @Column(nullable = false)
    private double temperatura;
    @Column(nullable = false)
    private int umidade;
    @Column(nullable = false)
    private int solo;
    @Column(nullable = false)
    private double ph;
    @Column(nullable = false)
    private int luminosidade;
    @Column(nullable = false)
    private double vento;
    @Column(nullable = false)
    private double chuva;
    @Column(nullable = false)
    private int sinal;
    @Column(nullable = false)
    private LocalDateTime ultimaLeitura;
    @Column(length = 80)
    private String area;
    @Column(nullable = false, length = 20)
    private String tipo;

    public Sensor() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getRobotId() { return robotId; }
    public void setRobotId(String robotId) { this.robotId = robotId; }
    public String getEquipamento() { return equipamento; }
    public void setEquipamento(String equipamento) { this.equipamento = equipamento; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }
    public int getUmidade() { return umidade; }
    public void setUmidade(int umidade) { this.umidade = umidade; }
    public int getSolo() { return solo; }
    public void setSolo(int solo) { this.solo = solo; }
    public double getPh() { return ph; }
    public void setPh(double ph) { this.ph = ph; }
    public int getLuminosidade() { return luminosidade; }
    public void setLuminosidade(int luminosidade) { this.luminosidade = luminosidade; }
    public double getVento() { return vento; }
    public void setVento(double vento) { this.vento = vento; }
    public double getChuva() { return chuva; }
    public void setChuva(double chuva) { this.chuva = chuva; }
    public int getSinal() { return sinal; }
    public void setSinal(int sinal) { this.sinal = sinal; }
    public LocalDateTime getUltimaLeitura() { return ultimaLeitura; }
    public void setUltimaLeitura(LocalDateTime ultimaLeitura) { this.ultimaLeitura = ultimaLeitura; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
