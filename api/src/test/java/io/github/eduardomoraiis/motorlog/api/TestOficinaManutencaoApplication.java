package io.github.eduardomoraiis.motorlog.api;

import org.springframework.boot.SpringApplication;

public class TestOficinaManutencaoApplication {

	public static void main(String[] args) {
		SpringApplication.from(MotorlogApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
