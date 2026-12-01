package br.senai.monitoramento.repository;

import br.senai.monitoramento.models.Maquinas;
import br.senai.monitoramento.models.Producao;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Guarda máquinas e registros de produção em arquivos JSON.
 * Lê os arquivos ao iniciar e reescreve a cada alteração, então os dados
 * sobrevivem a um reinício da aplicação. A pasta vem da variável DADOS_DIR.
 */
@Repository
public class MaquinaRepository {

    private static final String ARQUIVO_MAQUINAS = "maquinas.json";
    private static final String ARQUIVO_PRODUCAO = "producao.json";

    private final JsonMapper mapper;
    private final Path pasta;
    private final List<Maquinas> maquinas;
    private final List<Producao> producao;

    public MaquinaRepository(JsonMapper mapper, @Value("${app.dados-dir}") String pasta) {
        this.mapper = mapper;
        this.pasta = Path.of(pasta);
        this.maquinas = ler(ARQUIVO_MAQUINAS, Maquinas.class);
        this.producao = ler(ARQUIVO_PRODUCAO, Producao.class);
    }

    public synchronized List<Maquinas> listarMaquinas() {
        return List.copyOf(maquinas);
    }

    public synchronized Optional<Maquinas> buscarMaquina(Long id) {
        return maquinas.stream().filter(m -> m.id().equals(id)).findFirst();
    }

    public synchronized Maquinas cadastrarMaquina(Maquinas dados) {
        // considera também a produção para não reaproveitar o id de uma máquina removida
        long proximoId = Math.max(
                maquinas.stream().mapToLong(Maquinas::id).max().orElse(0),
                producao.stream().mapToLong(Producao::maquinaId).max().orElse(0)) + 1;
        Maquinas nova = dados.comId(proximoId);
        maquinas.add(nova);
        gravar(ARQUIVO_MAQUINAS, maquinas);
        return nova;
    }

    public synchronized Optional<Maquinas> atualizarMaquina(Long id, Maquinas dados) {
        for (int i = 0; i < maquinas.size(); i++) {
            if (maquinas.get(i).id().equals(id)) {
                Maquinas atualizada = dados.comId(id);
                maquinas.set(i, atualizada);
                gravar(ARQUIVO_MAQUINAS, maquinas);
                return Optional.of(atualizada);
            }
        }
        return Optional.empty();
    }

    public synchronized boolean removerMaquina(Long id) {
        boolean removeu = maquinas.removeIf(m -> m.id().equals(id));
        if (removeu) {
            gravar(ARQUIVO_MAQUINAS, maquinas);
        }
        return removeu;
    }

    public synchronized List<Producao> listarProducao(Long maquinaId) {
        return producao.stream()
                .filter(p -> maquinaId == null || p.maquinaId().equals(maquinaId))
                .toList();
    }

    public synchronized Producao registrarProducao(Producao registro) {
        producao.add(registro);
        gravar(ARQUIVO_PRODUCAO, producao);
        return registro;
    }

    private <T> List<T> ler(String nome, Class<T> tipo) {
        Path arquivo = pasta.resolve(nome);
        if (!Files.exists(arquivo)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(mapper.readValue(arquivo.toFile(),
                mapper.getTypeFactory().constructCollectionType(List.class, tipo)));
    }

    private void gravar(String nome, List<?> dados) {
        try {
            Files.createDirectories(pasta);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível criar a pasta " + pasta, e);
        }
        mapper.writerWithDefaultPrettyPrinter().writeValue(pasta.resolve(nome).toFile(), dados);
    }
}
