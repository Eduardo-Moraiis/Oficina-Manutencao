package io.github.eduardomoraiis.oficina.manutencao;

import org.springframework.boot.SpringApplication;

public class TestOficinaManutencaoApplication {

	public static void main(String[] args) {
		SpringApplication.from(OficinaManutencaoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
