package com.nexcart.catalog_service.application.service;
import com.nexcart.catalog_service.application.command.AssociateAttributeDefinitionCommand;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;
public interface AttributeSetMembershipService {
    AttributeSet associate(AssociateAttributeDefinitionCommand command);
}
