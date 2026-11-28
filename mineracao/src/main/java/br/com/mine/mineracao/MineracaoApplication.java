package br.com.mine.mineracao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class MineracaoApplication {
	public static void main(String[] args) {
		SpringApplication.run(MineracaoApplication.class, args);
	}

}
