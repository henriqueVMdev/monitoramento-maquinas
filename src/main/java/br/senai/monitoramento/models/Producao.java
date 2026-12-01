package br.senai.monitoramento.models;

/**
 * Registro de produção e consumo de uma máquina (RF02).
 * A lista desses registros forma o histórico de produção e consumo.
 */
public record Producao(Long maquinaId, Double consumoKw, String horarioAcionamento, Integer pecasProduzidas) {
}
