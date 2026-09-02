package com.divisosoft.service.mapper;

import com.divisosoft.domain.Department;
import com.divisosoft.domain.Location;
import com.divisosoft.domain.Ticket;
import com.divisosoft.domain.User;
import com.divisosoft.domain.Ward;
import com.divisosoft.service.dto.DepartmentDTO;
import com.divisosoft.service.dto.LocationDTO;
import com.divisosoft.service.dto.TicketDTO;
import com.divisosoft.service.dto.UserDTO;
import com.divisosoft.service.dto.WardDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Ticket} and its DTO {@link TicketDTO}.
 */
@Mapper(componentModel = "spring")
public interface TicketMapper extends EntityMapper<TicketDTO, Ticket> {
    @Mapping(target = "reportedBy", source = "reportedBy", qualifiedByName = "userLogin")
    @Mapping(target = "location", source = "location", qualifiedByName = "locationId")
    @Mapping(target = "ward", source = "ward", qualifiedByName = "wardId")
    @Mapping(target = "assignedDepartment", source = "assignedDepartment", qualifiedByName = "departmentId")
    @Mapping(target = "duplicateTicket", source = "duplicateTicket", qualifiedByName = "ticketId")
    TicketDTO toDto(Ticket s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("locationId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LocationDTO toDtoLocationId(Location location);

    @Named("wardId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    WardDTO toDtoWardId(Ward ward);

    @Named("departmentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DepartmentDTO toDtoDepartmentId(Department department);

    @Named("ticketId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TicketDTO toDtoTicketId(Ticket ticket);
}
