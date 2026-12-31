package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.*;
import com.nexcart.catalog_service.domain.attribute.*;
import com.nexcart.catalog_service.domain.exception.ResourceNotFoundException;
import com.nexcart.catalog_service.domain.product.*;
import com.nexcart.catalog_service.domain.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;
@Service
@Transactional(readOnly=true)
public class ProductVariantServiceImpl implements ProductVariantService {
    private final ProductVariantRepository variants;
    private final ProductRepository products;
    private final AttributeSetRepository sets;
    private final ProductAttributeNormalizer normalizer;
    public ProductVariantServiceImpl(ProductVariantRepository variants,ProductRepository products,AttributeSetRepository sets,ProductAttributeNormalizer normalizer){this.variants=variants;this.products=products;this.sets=sets;this.normalizer=normalizer;}
    private Product product(UUID tenantId,UUID productId){return products.findById(tenantId,productId).orElseThrow(()->new ResourceNotFoundException("Product not found"));}
    private Product lockedProduct(UUID tenantId,UUID productId){return products.findByIdForShare(tenantId,productId).orElseThrow(()->new ResourceNotFoundException("Product not found"));}
    private AttributeSet set(Product product){return sets.findById(product.tenantId(),product.attributeSetId()).orElseThrow(()->new ResourceNotFoundException("Attribute set not found"));}
    private ProductVariant variant(UUID tenantId,UUID productId,UUID variantId){return variants.findById(tenantId,productId,variantId).orElseThrow(()->new ResourceNotFoundException("Variant not found"));}
    @Override @Transactional public ProductVariant create(CreateVariantCommand c){
        Product p=lockedProduct(c.tenantId(),c.productId());AttributeSet s=set(p);
        if(variants.findBySku(c.tenantId(),c.sku()).isPresent())throw new IllegalStateException("SKU already exists");
        List<AttributeValue> values=normalizer.normalize(s,AttributeScope.VARIANT,c.attributes());
        ProductVariant v=ProductVariant.createDraft(p,s,c.sku(),c.name(),null,values);
        VariantConfigurationGuard.ensureUnique(s,v,variants.findAllByProductId(c.tenantId(),c.productId()));
        return variants.save(v);
    }
    @Override @Transactional public ProductVariant update(UpdateVariantCommand c){
        Product p=lockedProduct(c.tenantId(),c.productId());AttributeSet s=set(p);ProductVariant old=variant(c.tenantId(),c.productId(),c.variantId());
        if(old.status()==VariantStatus.ARCHIVED||p.status()==ProductStatus.ARCHIVED)throw new IllegalStateException("Archived items cannot be modified");
        String sku=c.sku()==null?old.sku():c.sku();
        if(!sku.equals(old.sku())&&variants.findBySku(c.tenantId(),sku).isPresent())throw new IllegalStateException("SKU already exists");
        Map<String,Object> merged=new LinkedHashMap<>();for(AttributeValue a:old.attributes())merged.put(a.code(),a.value());
        if(c.attributes()!=null)merged.putAll(c.attributes());
        List<AttributeValue> values=normalizer.normalize(s,AttributeScope.VARIANT,merged);
        ProductVariant v=new ProductVariant(old.id(),old.tenantId(),old.productId(),sku,c.name()==null?old.name():c.name(),old.barcode(),values,old.status(),old.createdAt(),Instant.now(),old.version());
        v=v.updateAttributes(p,s,values);
        VariantConfigurationGuard.ensureUnique(s,v,variants.findAllByProductId(c.tenantId(),c.productId()));
        return variants.save(v);
    }
    @Override public Optional<ProductVariant> get(UUID t,UUID p,UUID v){return variants.findById(t,p,v);}
    @Override public List<ProductVariant> list(UUID t,UUID p){product(t,p);return variants.findAllByProductId(t,p);}
    @Override @Transactional public ProductVariant activate(UUID t,UUID p,UUID v){Product parent=lockedProduct(t,p);if(parent.status()==ProductStatus.ARCHIVED)throw new IllegalStateException("Parent archived");return variants.save(variant(t,p,v).activate());}
    @Override @Transactional public ProductVariant deactivate(UUID t,UUID p,UUID v){return variants.save(variant(t,p,v).deactivate());}
    @Override @Transactional public ProductVariant archive(UUID t,UUID p,UUID v){return variants.save(variant(t,p,v).archive());}
}
