package br.senai.monitoramento.controller;

import br.senai.monitoramento.models.Maquinas;
import br.senai.monitoramento.models.Producao;
import br.senai.monitoramento.repository.MaquinaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MaquinaControllers {

    record Mensagem(String mensagem) {}

    record Status(String status, String mensagem) {}

    record Versao(String aplicacao, String versao) {}

    private final MaquinaRepository repository;
    private final String versao;

    public MaquinaControllers(MaquinaRepository repository, @Value("${app.versao}") String versao) {
        this.repository = repository;
        this.versao = versao;
    }

    @GetMapping("/")
    public Mensagem inicio() {
        return new Mensagem("Bem-vindo à API de Monitoramento de Máquinas Industriais da CloudTech Solutions");
    }

    @GetMapping("/status")
    public Status status() {
        return new Status("online", "Aplicação de monitoramento em execução");
    }

    @GetMapping("/versao")
    public Versao versao() {
        return new Versao("monitoramento-maquinas", versao);
    }

    @GetMapping("/maquinas")
    public List<Maquinas> listarMaquinas() {
        return repository.listarMaquinas();
    }

    @GetMapping("/maquinas/{id}")
    public ResponseEntity<Maquinas> buscarMaquina(@PathVariable Long id) {
        return ResponseEntity.of(repository.buscarMaquina(id));
    }

    @PostMapping("/maquinas/cadastro")
    public ResponseEntity<?> cadastrarMaquina(@RequestBody Maquinas maquina) {
        if (dadosIncompletos(maquina)) {
            return ResponseEntity.badRequest()
                    .body(new Mensagem("Informe nome, tipo, setor e status da máquina"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.cadastrarMaquina(maquina));
    }

    @PutMapping("/maquinas/{id}")
    public ResponseEntity<?> atualizarMaquina(@PathVariable Long id, @RequestBody Maquinas maquina) {
        if (dadosIncompletos(maquina)) {
            return ResponseEntity.badRequest()
                    .body(new Mensagem("Informe nome, tipo, setor e status da máquina"));
        }
        return ResponseEntity.of(repository.atualizarMaquina(id, maquina));
    }

    @DeleteMapping("/maquinas/{id}")
    public ResponseEntity<Mensagem> removerMaquina(@PathVariable Long id) {
        if (!repository.removerMaquina(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new Mensagem("Máquina " + id + " removida"));
    }

    @PostMapping("/producao")
    public ResponseEntity<?> registrarProducao(@RequestBody Producao registro) {
        if (registro.maquinaId() == null || registro.consumoKw() == null
                || vazio(registro.horarioAcionamento()) || registro.pecasProduzidas() == null) {
            return ResponseEntity.badRequest()
                    .body(new Mensagem("Informe maquinaId, consumoKw, horarioAcionamento e pecasProduzidas"));
        }
        if (repository.buscarMaquina(registro.maquinaId()).isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new Mensagem("Máquina " + registro.maquinaId() + " não cadastrada"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.registrarProducao(registro));
    }

    @GetMapping("/producao")
    public List<Producao> listarProducao(@RequestParam(required = false) Long maquinaId) {
        return repository.listarProducao(maquinaId);
    }

    private static boolean dadosIncompletos(Maquinas m) {
        return vazio(m.nome()) || vazio(m.tipo()) || vazio(m.setor()) || vazio(m.status());
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
