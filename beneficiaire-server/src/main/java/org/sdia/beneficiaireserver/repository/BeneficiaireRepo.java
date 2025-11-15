package org.sdia.beneficiaireserver.repository;

import org.sdia.beneficiaireserver.entities.Beneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface BeneficiaireRepo extends JpaRepository<Beneficiaire, Long> {
}
