package org.sdia.beneficiaireserver;

import org.sdia.beneficiaireserver.entities.Beneficiaire;
import org.sdia.beneficiaireserver.entities.BeneficiaireType;
import org.sdia.beneficiaireserver.repository.BeneficiaireRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.UUID;

@SpringBootApplication
public class BeneficiaireServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(BeneficiaireServerApplication.class, args);
	}
	@Bean
	CommandLineRunner commandLineRunner(BeneficiaireRepo beneficiaireRepository) {
		return args -> {
			beneficiaireRepository.save(Beneficiaire.builder()
					.nom("Hoda")
					.prenom("Amrani")
					.rib(UUID.randomUUID())
					.type(BeneficiaireType.Physique)
					.build()
			);

			beneficiaireRepository.save(Beneficiaire.builder()
					.nom("Ali")
					.prenom("Benali")
					.rib(UUID.randomUUID())
					.type(BeneficiaireType.Physique)
					.build()
			);

			beneficiaireRepository.save(Beneficiaire.builder()
					.nom("MarwanCorp")
					.prenom("—") // ou laisse null si tu préfères
					.rib(UUID.randomUUID())
					.type(BeneficiaireType.Morale)
					.build()
			);

			beneficiaireRepository.findAll().forEach(b -> {
				System.out.println("======================");
				System.out.println(b.getId());
				System.out.println(b.getNom());
				System.out.println(b.getPrenom());
				System.out.println(b.getRib());
				System.out.println(b.getType());
			});
			System.out.println("======================");
		};
	}
}
