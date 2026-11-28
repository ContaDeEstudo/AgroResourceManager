package br.com.arm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alertas")
public class Alerta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 30)
    private String tipo;
    @Column(nullable = false, length = 140)
    private String titulo;
    @Column(nullable = false, length = 255)
    private String detalhe;
    @Column(nullable = false, length = 20)
    private String nivel;
    @Column(nullable = false)
    private LocalDateTime criadoEm;
    @Column(nullable = false)
    private boolean visualizado;

    public Alerta() {}
    public Long getId() { return id; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDetalhe() { return detalhe; }
    public void setDetalhe(String detalhe) { this.detalhe = detalhe; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    public boolean isVisualizado() { return visualizado; }
    public void setVisualizado(boolean visualizado) { this.visualizado = visualizado; }
}
