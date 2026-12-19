package com.monetra.monetra.marketdata.infrastructure.persistence.repository;

import com.monetra.monetra.marketdata.application.port.out.InstrumentIconRepository;
import com.monetra.monetra.marketdata.domain.model.IconContent;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.marketdata.infrastructure.persistence.entity.InstrumentIconEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Adapter of the {@link InstrumentIconRepository} out port.
 */
@Repository
@RequiredArgsConstructor
public class InstrumentIconRepositoryAdapter implements InstrumentIconRepository {

    private final SpringDataInstrumentIconRepository icons;

    @Override
    public void save(InstrumentId id, IconContent content) {
        InstrumentIconEntity entity = icons.findById(id.value()).orElseGet(() -> new InstrumentIconEntity(id.value()));
        entity.setContentType(content.contentType());
        entity.setContent(content.bytes());
        icons.save(entity);
    }

    @Override
    public Optional<IconContent> find(InstrumentId id) {
        return icons.findById(id.value())
                .map(entity -> IconContent.restore(entity.getContent(), entity.getContentType()));
    }

    @Override
    public void delete(InstrumentId id) {
        icons.deleteById(id.value());
    }
}
