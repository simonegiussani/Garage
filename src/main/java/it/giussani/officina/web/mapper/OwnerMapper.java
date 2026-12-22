package it.giussani.officina.web.mapper;

import it.giussani.officina.persistence.model.Owner;
import it.giussani.officina.web.model.OwnerDTO;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class OwnerMapper {

    public OwnerDTO toDTO(Owner owner) {
        return new OwnerDTO(
                owner.getId(),
                owner.getTaxCode(),
                owner.getFirstName(),
                owner.getLastName(),
                owner.getPhone(),
                owner.getEmail());
    }

    public List<OwnerDTO> toDTOList(List<Owner> owners) {
        return owners.stream().map(this::toDTO).toList();
    }
}
