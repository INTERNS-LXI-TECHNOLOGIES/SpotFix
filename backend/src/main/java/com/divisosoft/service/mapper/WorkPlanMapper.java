package com.divisosoft.service.mapper;

import com.divisosoft.domain.Department;
import com.divisosoft.domain.Ticket;
import com.divisosoft.domain.WorkPlan;
import com.divisosoft.service.dto.DepartmentDTO;
import com.divisosoft.service.dto.TicketDTO;
import com.divisosoft.service.dto.WorkPlanDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link WorkPlan} and its DTO {@link WorkPlanDTO}.
 */
@Mapper(componentModel = "spring")
public interface WorkPlanMapper extends EntityMapper<WorkPlanDTO, WorkPlan> {
    @Mapping(target = "ticket", source = "ticket", qualifiedByName = "ticketId")
    @Mapping(target = "department", source = "department", qualifiedByName = "departmentId")
    WorkPlanDTO toDto(WorkPlan s);

    @Named("ticketId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TicketDTO toDtoTicketId(Ticket ticket);

    @Named("departmentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DepartmentDTO toDtoDepartmentId(Department department);
}
