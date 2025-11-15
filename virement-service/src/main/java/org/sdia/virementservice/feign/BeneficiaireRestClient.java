package org.sdia.virementservice.feign;

import org.sdia.virementservice.entities.model.Beneficiaire;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="beneficiaire-server")
public interface BeneficiaireRestClient {

    @GetMapping("/beneficiaires/{id}")
    Beneficiaire getBeneficiaireById(@PathVariable("id") Long id);

    @GetMapping("/beneficiaires")
    PagedModel<Beneficiaire> getBeneficiaires();
}