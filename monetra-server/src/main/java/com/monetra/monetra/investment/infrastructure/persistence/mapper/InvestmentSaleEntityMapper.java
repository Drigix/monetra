package com.monetra.monetra.investment.infrastructure.persistence.mapper;

import com.monetra.monetra.investment.domain.model.InvestmentDescription;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.InvestmentSale;
import com.monetra.monetra.investment.domain.model.InvestmentSaleId;
import com.monetra.monetra.investment.infrastructure.persistence.entity.InvestmentSaleEntity;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;
import org.springframework.stereotype.Component;

/**
 * Maps between {@link InvestmentSale} and {@link InvestmentSaleEntity}.
 * A sale keeps its own copy of everything it needs (purchase and sale value, dates, description),
 * so it never loads the sold investment, which is deleted after the sale anyway.
 */
@Component
public class InvestmentSaleEntityMapper {

    public InvestmentSale toDomain(InvestmentSaleEntity entity) {
        return InvestmentSale.restore(
                new InvestmentSaleId(entity.getId()),
                new UserId(entity.getUserId()),
                new InvestmentId(entity.getInvestmentId()),
                entity.getType(),
                new InvestmentDescription(entity.getDescription()),
                ExternalLink.ofNullable(entity.getLinkUrl()),
                entity.getPurchaseDate(),
                entity.getSaleDate(),
                Money.of(entity.getPurchaseValue(), entity.getCurrency()),
                Money.of(entity.getSaleValue(), entity.getCurrency()),
                entity.getCreatedAt());
    }

    /**
     * A sale is never changed, so there is no {@code copyToEntity}: it is only ever inserted.
     */
    public InvestmentSaleEntity toNewEntity(InvestmentSale sale) {
        InvestmentSaleEntity entity = new InvestmentSaleEntity(sale.id().value(), sale.ownerId().value());
        entity.setInvestmentId(sale.investmentId().value());
        entity.setType(sale.type());
        entity.setDescription(sale.description().value());
        entity.setLinkUrl(sale.link().map(ExternalLink::value).orElse(null));
        entity.setPurchaseDate(sale.purchaseDate());
        entity.setSaleDate(sale.saleDate());
        entity.setPurchaseValue(sale.purchaseValue().amount());
        entity.setSaleValue(sale.saleValue().amount());
        entity.setCurrency(sale.saleValue().currency());
        entity.setCreatedAt(sale.createdAt());
        return entity;
    }
}
