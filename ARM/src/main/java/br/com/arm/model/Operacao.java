package br.com.arm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "operacoes")
public class Operacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "recurso_id", nullable = false)
    private Recurso recurso;

    @Column(nullable = false, length = 120)
    private String atividade;

    @Column(nullable = false, length = 80)
    private String talhao;

    @Column(nullable = false, length = 80)
    private String rota;

    @Column(nullable = false, length = 20)
    private String modo = "Autônomo";

    @Column(nullable = false, length = 30)
    private String status = "Planejada";

    @Column(nullable = false)
    private int progresso;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    private LocalDateTime iniciadaEm;
    private LocalDateTime concluidaEm;

    public Operacao() {}

    @PrePersist
    void prePersist() { if (criadaEm == null) criadaEm = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Recurso getRecurso() { return recurso; }
    public void setRecurso(Recurso recurso) { this.recurso = recurso; }
    public String getAtividade() { return atividade; }
    public void setAtividade(String atividade) { this.atividade = atividade; }
    public String getTalhao() { return talhao; }
    public void setTalhao(String talhao) { this.talhao = talhao; }
    public String getRota() { return rota; }
    public void setRota(String rota) { this.rota = rota; }
    public String getModo() { return modo; }
    public void setModo(String modo) { this.modo = modo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getProgresso() { return progresso; }
    public void setProgresso(int progresso) { this.progresso = progresso; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public LocalDateTime getIniciadaEm() { return iniciadaEm; }
    public void setIniciadaEm(LocalDateTime iniciadaEm) { this.iniciadaEm = iniciadaEm; }
    public LocalDateTime getConcluidaEm() { return concluidaEm; }
    public void setConcluidaEm(LocalDateTime concluidaEm) { this.concluidaEm = concluidaEm; }
}
