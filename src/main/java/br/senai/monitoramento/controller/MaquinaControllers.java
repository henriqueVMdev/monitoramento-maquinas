package br.senai.monitoramento.controller;

import br.senai.monitoramento.repository.MaquinaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
