package org.sdia.virementservice;

import org.sdia.virementservice.entities.Virement;
import org.sdia.virementservice.entities.enums.VirementType;
import org.sdia.virementservice.entities.model.Beneficiaire;
import org.sdia.virementservice.feign.BeneficiaireRestClient;
import org.sdia.virementservice.repository.VirementRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.util.Collection;
import java.util.Date;
import java.util.UUID;

@SpringBootApplication
@EnableFeignClients
public class VirementServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VirementServiceApplication.class, args);
	}


	@Bean
	CommandLineRunner commandLineRunner(VirementRepository virementRepository, BeneficiaireRestClient beneficiaireRestClient) {
		return args -> {
			Collection<Beneficiaire> beneficiaires = beneficiaireRestClient.getBeneficiaires().getContent();
			beneficiaires.forEach(beneficiaire -> {
				Virement virement = Virement.builder()
						.beneficiaireId(beneficiaire.getId())
						.ribSource(UUID.randomUUID()) // rib source simulé
						.montant(1000 + Math.random() * 9000) // montant aléatoire entre 1000 et 10000
						.description("Virement vers " + beneficiaire.getNom())
						.dateVirement(new Date())
						.type(Math.random() > 0.5 ? VirementType.Normal : VirementType.Instantane)
						.build();

				virementRepository.save(virement);
			});
		};

	}

}
