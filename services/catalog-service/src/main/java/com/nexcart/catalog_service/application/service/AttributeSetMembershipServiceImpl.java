package com.nexcart.catalog_service.application.service;
import com.nexcart.catalog_service.application.command.AssociateAttributeDefinitionCommand;
import com.nexcart.catalog_service.domain.attribute.*;
import com.nexcart.catalog_service.domain.repository.*;
import com.nexcart.catalog_service.domain.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class AttributeSetMembershipServiceImpl implements AttributeSetMembershipService {
    private final AttributeSetRepository sets;
    private final AttributeDefinitionRepository definitions;
    private final AttributeSetMembershipRepository membership;
    public AttributeSetMembershipServiceImpl(AttributeSetRepository sets,AttributeDefinitionRepository definitions,AttributeSetMembershipRepository membership){this.sets=sets;this.definitions=definitions;this.membership=membership;}
    @Override @Transactional
    public AttributeSet associate(AssociateAttributeDefinitionCommand c){
        AttributeSet set=sets.findById(c.tenantId(),c.attributeSetId()).orElseThrow(()->new ResourceNotFoundException("Attribute set not found"));
        AttributeDefinition definition=definitions.findById(c.tenantId(),c.definitionId()).orElseThrow(()->new ResourceNotFoundException("Attribute definition not found"));
        Optional<AttributeDefinition> existing=set.definitions().stream().filter(d->d.code().equals(definition.code())).findFirst();
        if(existing.isPresent()&&!existing.get().id().equals(definition.id()))throw new IllegalStateException("Attribute code already bound to a different definition in this set");
        membership.add(c.tenantId(),c.attributeSetId(),c.definitionId());
        return sets.findById(c.tenantId(),c.attributeSetId()).orElseThrow();
    }
}
