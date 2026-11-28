package br.com.arm.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "recursos")
public class Recurso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String nome;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String tipo;

    @Column(length = 80)
    private String modelo;

    @Column(length = 80)
    private String fabricante;

    @Column(unique = true, length = 50)
    private String patrimonio;

    @Column(length = 30)
    private String sensorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusRecurso status = StatusRecurso.DISPONIVEL;

    public Recurso() {}
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getFabricante() { return fabricante; }
    public void setFabricante(String fabricante) { this.fabricante = fabricante; }
    public String getPatrimonio() { return patrimonio; }
    public void setPatrimonio(String patrimonio) { this.patrimonio = patrimonio; }
    public String getSensorId() { return sensorId; }
    public void setSensorId(String sensorId) { this.sensorId = sensorId; }
    public StatusRecurso getStatus() { return status; }
    public void setStatus(StatusRecurso status) { this.status = status; }
}
