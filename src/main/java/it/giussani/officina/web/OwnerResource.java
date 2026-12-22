package it.giussani.officina.web;

import it.giussani.officina.persistence.model.Owner;
import it.giussani.officina.service.OwnerService;
import it.giussani.officina.service.Result;
import it.giussani.officina.web.mapper.ErrorMapper;
import it.giussani.officina.web.mapper.OwnerMapper;
import it.giussani.officina.web.model.NewOwnerRequest;
import it.giussani.officina.web.model.OwnerDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/owners")
public class OwnerResource {

    private final OwnerService ownerService;
    private final OwnerMapper ownerMapper;
    private final ErrorMapper errorMapper;

    public OwnerResource(OwnerService ownerService, OwnerMapper ownerMapper, ErrorMapper errorMapper) {
        this.ownerService = ownerService;
        this.ownerMapper = ownerMapper;
        this.errorMapper = errorMapper;
    }

    @GET
    public List<OwnerDTO> findAll() {
        return ownerMapper.toDTOList(ownerService.findAll());
    }

    @POST
    public Response create(@NotNull @Valid NewOwnerRequest data) {
        Result<Owner> result = ownerService.create(
                data.taxCode(), data.firstName(), data.lastName(), data.phone(), data.email());
        if (!result.ok()) {
            return errorMapper.toResponse(result);
        }
        return Response.status(Response.Status.CREATED).entity(ownerMapper.toDTO(result.data())).build();
    }
}
