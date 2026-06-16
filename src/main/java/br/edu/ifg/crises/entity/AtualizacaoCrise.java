package br.edu.ifg.crises.entity;

import br.edu.ifg.crises.enums.StatusCrise;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "atualizacao_crise")
public class AtualizacaoCrise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crise_id", nullable = false)
    private Crise crise;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "novo_status", nullable = false)
    private StatusCrise novoStatus;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Crise getCrise() { return crise; }
    public void setCrise(Crise crise) { this.crise = crise; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public StatusCrise getNovoStatus() { return novoStatus; }
    public void setNovoStatus(StatusCrise novoStatus) { this.novoStatus = novoStatus; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }
}