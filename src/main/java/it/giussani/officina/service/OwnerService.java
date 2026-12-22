package it.giussani.officina.service;

import io.quarkus.panache.common.Sort;
import it.giussani.officina.persistence.model.Owner;
import it.giussani.officina.persistence.repository.OwnerRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import java.util.List;

@ApplicationScoped
public class OwnerService {

    private final OwnerRepository ownerRepository;

    public OwnerService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    public List<Owner> findAll() {
        return ownerRepository.listAll(Sort.by("lastName", "firstName"));
    }

    @Transactional
    public Owner create(String taxCode, String firstName, String lastName, String phone, String email) {
        String normalizedTaxCode = taxCode.toUpperCase();
        if (ownerRepository.findByTaxCode(normalizedTaxCode) != null) {
            throw new ApiException(Response.Status.CONFLICT, "Tax code already registered");
        }

        Owner owner = new Owner();
        owner.setTaxCode(normalizedTaxCode);
        owner.setFirstName(firstName.strip());
        owner.setLastName(lastName.strip());
        owner.setPhone(phone);
        owner.setEmail(email);

        ownerRepository.persist(owner);
        return owner;
    }
}
