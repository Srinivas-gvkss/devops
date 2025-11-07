package com.gvkss.patil.user_service.config;

import com.gvkss.patil.user_service.entity.Department;
import com.gvkss.patil.user_service.entity.Role;
import com.gvkss.patil.user_service.enums.DepartmentType;
import com.gvkss.patil.user_service.enums.UserRole;
import com.gvkss.patil.user_service.repository.DepartmentRepository;
import com.gvkss.patil.user_service.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Data initializer that runs on application startup to create default data.
 * This ensures that essential roles and departments exist in the database.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Starting data initialization...");
        
        initializeRoles();
        initializeDepartments();
        
        log.info("Data initialization completed successfully");
    }
    
    /**
     * Initialize default roles if they don't exist
     */
    private void initializeRoles() {
        log.info("Initializing default roles...");
        
        // Check if roles already exist
        if (roleRepository.count() > 0) {
            log.info("Roles already exist, skipping role initialization");
            return;
        }
        
        // Create default roles
        Role endUser = Role.builder()
                .name("End User")
                .code("END_USER")
                .description("Basic user who can submit and track personal tickets")
                .roleType(UserRole.END_USER)
                .accessLevel(1)
                .isActive(true)
                .isSystemDefined(true)
                .permissions("[\"SUBMIT_TICKETS\", \"VIEW_OWN_TICKETS\", \"UPDATE_PROFILE\", \"ACCESS_KNOWLEDGE_BASE\"]")
                .build();
        
        Role supportAgent = Role.builder()
                .name("Support Agent")
                .code("SUPPORT_AGENT")
                .description("Handles assigned tickets within specialization")
                .roleType(UserRole.SUPPORT_AGENT)
                .accessLevel(2)
                .isActive(true)
                .isSystemDefined(true)
                .permissions("[\"HANDLE_ASSIGNED_TICKETS\", \"VIEW_TEAM_QUEUE\", \"ACCESS_KNOWLEDGE_BASE\", \"UPDATE_TICKET_STATUS\"]")
                .build();
        
        Role teamLead = Role.builder()
                .name("Team Lead")
                .code("TEAM_LEAD")
                .description("Manages team workload and performance")
                .roleType(UserRole.TEAM_LEAD)
                .accessLevel(3)
                .isActive(true)
                .isSystemDefined(true)
                .permissions("[\"MANAGE_TEAM_WORKLOAD\", \"VIEW_TEAM_PERFORMANCE\", \"ASSIGN_TICKETS\", \"ACCESS_TEAM_REPORTS\"]")
                .build();
        
        Role departmentHead = Role.builder()
                .name("Department Head")
                .code("DEPARTMENT_HEAD")
                .description("Departmental oversight and reporting")
                .roleType(UserRole.DEPARTMENT_HEAD)
                .accessLevel(4)
                .isActive(true)
                .isSystemDefined(true)
                .permissions("[\"DEPARTMENTAL_OVERSIGHT\", \"VIEW_DEPARTMENT_REPORTS\", \"MANAGE_DEPARTMENT_USERS\", \"ACCESS_ANALYTICS\"]")
                .build();
        
        Role systemAdmin = Role.builder()
                .name("System Administrator")
                .code("SYSTEM_ADMIN")
                .description("Full system access and management")
                .roleType(UserRole.SYSTEM_ADMIN)
                .accessLevel(5)
                .isActive(true)
                .isSystemDefined(true)
                .permissions("[\"FULL_SYSTEM_ACCESS\", \"USER_MANAGEMENT\", \"SYSTEM_CONFIGURATION\", \"ALL_REPORTS\"]")
                .build();
        
        // Save roles
        roleRepository.save(endUser);
        roleRepository.save(supportAgent);
        roleRepository.save(teamLead);
        roleRepository.save(departmentHead);
        roleRepository.save(systemAdmin);
        
        log.info("Default roles initialized successfully");
    }
    
    /**
     * Initialize default departments if they don't exist
     */
    private void initializeDepartments() {
        log.info("Initializing default departments...");
        
        // Check if departments already exist
        if (departmentRepository.count() > 0) {
            log.info("Departments already exist, skipping department initialization");
            return;
        }
        
        // Create default departments
        Department itInfra = Department.builder()
                .name("IT Infrastructure")
                .code("IT_INFRA")
                .description("Hardware, network, and basic troubleshooting support")
                .departmentType(DepartmentType.IT_INFRASTRUCTURE)
                .isActive(true)
                .contactEmail("it-infra@yourcompany.com")
                .contactPhone("000-000-0000")
                .location("IT Department")
                .build();
        
        Department appSupport = Department.builder()
                .name("Application Support")
                .code("APP_SUPPORT")
                .description("Business applications and software issues support")
                .departmentType(DepartmentType.APPLICATION_SUPPORT)
                .isActive(true)
                .contactEmail("app-support@yourcompany.com")
                .contactPhone("000-000-0000")
                .location("IT Department")
                .build();
        
        Department security = Department.builder()
                .name("Security Team")
                .code("SECURITY")
                .description("Access control, security incidents, and compliance")
                .departmentType(DepartmentType.SECURITY)
                .isActive(true)
                .contactEmail("security@yourcompany.com")
                .contactPhone("000-000-0000")
                .location("Security Department")
                .build();
        
        Department sapSupport = Department.builder()
                .name("SAP Support")
                .code("SAP_SUPPORT")
                .description("SAP functional and technical support for all modules")
                .departmentType(DepartmentType.SAP_SUPPORT)
                .isActive(true)
                .contactEmail("sap-support@yourcompany.com")
                .contactPhone("000-000-0000")
                .location("SAP Department")
                .build();
        
        Department general = Department.builder()
                .name("General Support")
                .code("GENERAL")
                .description("General IT support and miscellaneous issues")
                .departmentType(DepartmentType.GENERAL_IT)
                .isActive(true)
                .contactEmail("support@yourcompany.com")
                .contactPhone("000-000-0000")
                .location("IT Department")
                .build();
        
        // Save departments
        departmentRepository.save(itInfra);
        departmentRepository.save(appSupport);
        departmentRepository.save(security);
        departmentRepository.save(sapSupport);
        departmentRepository.save(general);
        
        log.info("Default departments initialized successfully");
    }
}