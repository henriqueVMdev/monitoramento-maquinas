package br.senai.monitoramento.models;

/**
 * Máquina industrial monitorada (RF01).
 * O id é gerado pela aplicação no cadastro.
 */
public record Maquinas(Long id, String nome, String tipo, String setor, String status) {

    public Maquinas comId(Long novoId) {
        return new Maquinas(novoId, nome, tipo, setor, status);
    }
}
