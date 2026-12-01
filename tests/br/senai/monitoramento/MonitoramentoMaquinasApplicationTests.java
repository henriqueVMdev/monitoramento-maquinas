package br.senai.monitoramento;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.dados-dir=target/dados-teste")
class MonitoramentoMaquinasApplicationTests {

	@Test
	void contextLoads() {
	}

}
