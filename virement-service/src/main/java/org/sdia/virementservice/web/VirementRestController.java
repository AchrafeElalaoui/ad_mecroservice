package org.sdia.virementservice.web;


import org.sdia.virementservice.entities.Virement;
import org.sdia.virementservice.feign.BeneficiaireRestClient;
import org.sdia.virementservice.repository.VirementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VirementRestController {
    @Autowired
    private VirementRepository virementRepository;
    @Autowired
    private BeneficiaireRestClient beneficiaireRestClient;

    @GetMapping("/virements/{id}")
    public Virement getVirement(@PathVariable Long id){
        Virement virement = virementRepository.findById(id).get();
        System.out.println("**********"+virement.getBeneficiaireId());
        virement.setBeneficiaire(beneficiaireRestClient.getBeneficiaireById(virement.getBeneficiaireId()));
        return virement;
    }


}
