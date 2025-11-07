package com.gvkss.patil.user_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.hibernate5.jakarta.Hibernate5JakartaModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Jackson configuration for handling Hibernate lazy loading proxies.
 * Registers Hibernate5Module to properly serialize Hibernate entities with lazy-loaded relationships.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Configuration
public class JacksonConfig {
    
    /**
     * Configure Jackson ObjectMapper to handle Hibernate lazy proxies.
     * This prevents "No serializer found for ByteBuddyInterceptor" errors
     * when serializing entities with lazy-loaded relationships.
     * 
     * @param builder Jackson2ObjectMapperBuilder
     * @return Configured ObjectMapper
     */
    @Bean
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        ObjectMapper objectMapper = builder.createXmlMapper(false).build();
        
        // Register Hibernate5 module to handle lazy-loaded proxies
        Hibernate5JakartaModule hibernate5Module = new Hibernate5JakartaModule();
        
        // Configure the module to NOT force lazy loading
        // This will serialize null for uninitialized lazy properties
        hibernate5Module.configure(Hibernate5JakartaModule.Feature.FORCE_LAZY_LOADING, false);
        
        // Serialize identifiers for lazy-loaded entities
        hibernate5Module.configure(Hibernate5JakartaModule.Feature.SERIALIZE_IDENTIFIER_FOR_LAZY_NOT_LOADED_OBJECTS, true);
        
        // Register the module
        objectMapper.registerModule(hibernate5Module);
        
        return objectMapper;
    }
}

